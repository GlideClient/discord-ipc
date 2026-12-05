/*
 * Copyright 2017 John Grosh (john.a.grosh@gmail.com).
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.jagrosh.discordipc.entities.pipe;

import com.jagrosh.discordipc.IPCClient;
import com.jagrosh.discordipc.IPCListener;
import com.jagrosh.discordipc.entities.Callback;
import com.jagrosh.discordipc.entities.DiscordBuild;
import com.jagrosh.discordipc.entities.Packet;
import com.jagrosh.discordipc.entities.User;
import com.jagrosh.discordipc.exceptions.NoDiscordClientException;
import org.json.JSONException;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.Map;
import java.util.UUID;

public abstract class Pipe {

    private static final Logger LOGGER = LoggerFactory.getLogger(Pipe.class);
    private static final int VERSION = 1;
    // Cap incoming IPC frame payloads to guard against OOM/NegativeArraySizeException on desynced streams.
    // Real Discord RPC frames are typically a few KB; increase if Discord ever introduces larger IPC payloads.
    protected static final int MAX_FRAME_SIZE = 1024 * 1024;
    private static final boolean IS_ON_WINDOWS = System.getProperty("os.name").toLowerCase().contains("win");
    private static final boolean IS_ON_LINUX = System.getProperty("os.name").toLowerCase().contains("linux");
    private static final String[] LINUX_SUBPATHS = {
        "",
        "/app/com.discordapp.Discord",
        "/app/com.discordapp.DiscordCanary",
        "/app/com.discordapp.DiscordPTB",
        "/snap.discord"
    };
    volatile PipeStatus status = PipeStatus.CONNECTING;
    IPCListener listener;
    private DiscordBuild build;
    private User currentUser;
    final IPCClient ipcClient;
    private final Map<String,Callback> callbacks;
    private final Object writeLock = new Object();

    Pipe(IPCClient ipcClient, Map<String, Callback> callbacks)
    {
        this.ipcClient = ipcClient;
        this.callbacks = callbacks;
    }

    public static Pipe openPipe(IPCClient ipcClient, long clientId, Map<String,Callback> callbacks,
                                DiscordBuild... preferredOrder) throws NoDiscordClientException
    {

        if(preferredOrder == null || preferredOrder.length == 0)
            preferredOrder = new DiscordBuild[]{DiscordBuild.ANY};

        Pipe pipe = null;

        // store some files so we can get the preferred client
        Pipe[] open = new Pipe[DiscordBuild.values().length];
        String[] subpaths = IS_ON_LINUX ? LINUX_SUBPATHS : new String[]{""};
        pipeSearch:
        for(int i = 0; i < 10; i++)
        {
            for(String subpath : subpaths)
            {
                try
                {
                    String location = getPipeLocation(i, subpath);
                    LOGGER.debug(String.format("Searching for IPC: %s", location));
                    pipe = createPipe(ipcClient, callbacks, location);

                    pipe.send(Packet.OpCode.HANDSHAKE, new JSONObject().put("v", VERSION).put("client_id", Long.toString(clientId)), null);

                    Packet p = pipe.read(); // this is a valid client at this point

                    JSONObject json = p.getJson();
                    JSONObject data = json != null ? json.optJSONObject("data") : null;
                    if(data == null)
                    {
                        throw new IOException("Discord IPC handshake returned null data for pipe " + i);
                    }
                    JSONObject config = data.optJSONObject("config");
                    String apiEndpoint = config != null ? config.optString("api_endpoint", null) : null;
                    pipe.build = DiscordBuild.from(apiEndpoint);

                    JSONObject userObj = data.optJSONObject("user");
                    if(userObj != null)
                    {
                        String idStr = userObj.optString("id", null);
                        String username = userObj.optString("username", null);
                        if(idStr != null && username != null)
                        {
                            try
                            {
                                pipe.currentUser = new User(
                                        username,
                                        userObj.optString("global_name", null),
                                        userObj.optString("discriminator", "0"),
                                        Long.parseLong(idStr),
                                        userObj.optString("avatar", null)
                                );
                            }
                            catch(NumberFormatException ignored) {}
                        }
                    }

                    LOGGER.debug(String.format("Found a valid client (%s) with packet: %s", pipe.build.name(), p.toString()));
                    // we're done if we found our first choice
                    if(pipe.build == preferredOrder[0] || DiscordBuild.ANY == preferredOrder[0])
                    {
                        LOGGER.info(String.format("Found preferred client: %s", pipe.build.name()));
                        break pipeSearch;
                    }

                    open[pipe.build.ordinal()] = pipe; // didn't find first choice yet, so store what we have
                    open[DiscordBuild.ANY.ordinal()] = pipe; // also store in 'any' for use later

                    pipe.build = null;
                    pipe = null;
                }
                catch(Exception ex)
                {
                    if(pipe != null)
                    {
                        try {
                            pipe.close();
                        } catch(Exception ignored) {}
                    }
                    pipe = null;
                }
            }
        }

        if(pipe == null)
        {
            // we already know we don't have our first pick
            // check each of the rest to see if we have that
            for(int i = 1; i < preferredOrder.length; i++)
            {
                DiscordBuild cb = preferredOrder[i];
                LOGGER.debug(String.format("Looking for client build: %s", cb.name()));
                if(open[cb.ordinal()] != null)
                {
                    pipe = open[cb.ordinal()];
                    open[cb.ordinal()] = null;
                    if(cb == DiscordBuild.ANY) // if we pulled this from the 'any' slot, we need to figure out which build it was
                    {
                        for(int k = 0; k < open.length; k++)
                        {
                            if(open[k] == pipe)
                            {
                                pipe.build = DiscordBuild.values()[k];
                                open[k] = null; // we don't want to close this
                            }
                        }
                    }
                    else pipe.build = cb;

                    LOGGER.info(String.format("Found preferred client: %s", pipe.build.name()));
                    break;
                }
            }
            if(pipe == null)
            {
                throw new NoDiscordClientException();
            }
        }
        // close unused files, except skip 'any' because its always a duplicate
        for(int i = 0; i < open.length; i++)
        {
            if(i == DiscordBuild.ANY.ordinal())
                continue;
            if(open[i] != null)
            {
                try {
                    open[i].close();
                } catch(Exception ex) {
                    // This isn't really important to applications and better
                    // as debug info
                    LOGGER.debug("Failed to close an open IPC pipe!", ex);
                }
            }
        }

        pipe.status = PipeStatus.CONNECTED;

        return pipe;
    }

    private static Pipe createPipe(IPCClient ipcClient, Map<String, Callback> callbacks, String location) {
        String osName = System.getProperty("os.name").toLowerCase();

        if (osName.contains("win"))
        {
            return new WindowsPipe(ipcClient, callbacks, location);
        }
        else
        {
            try {
                return new UnixPipe(ipcClient, callbacks, location);
            }
            catch (IOException e)
            {
                throw new RuntimeException(e);
            }
        }
    }

    /**
     * Sends json with the given {@link Packet.OpCode}.
     *
     * @param op The {@link Packet.OpCode} to send data with.
     * @param data The data to send.
     * @param callback callback for the response
     */
    public void send(Packet.OpCode op, JSONObject data, Callback callback)
    {
        try
        {
            String nonce = generateNonce();
            Packet p = new Packet(op, data.put("nonce",nonce));
            if(callback!=null && !callback.isEmpty())
                callbacks.put(nonce, callback);
            synchronized(writeLock)
            {
                write(p.toBytes());
            }
            LOGGER.debug(String.format("Sent packet: %s", p.toString()));
            if(listener != null)
                listener.onPacketSent(ipcClient, p);
        }
        catch(IOException ex)
        {
            LOGGER.error("Encountered an IOException while sending a packet and disconnected!");
            status = PipeStatus.DISCONNECTED;
            if(op != Packet.OpCode.CLOSE)
            {
                try {
                    close();
                } catch(IOException ignored) {}
            }
        }
    }

    /**
     * Blocks until reading a {@link Packet} or until the
     * read thread encounters bad data.
     *
     * @return A valid {@link Packet}.
     *
     * @throws IOException
     *         If the pipe breaks.
     * @throws JSONException
     *         If the read thread receives bad data.
     */
    public abstract Packet read() throws IOException, JSONException;

    public abstract void write(byte[] b) throws IOException;

    /**
     * Validates an incoming IPC frame header before allocating the payload buffer.
     * Converts invalid opcodes or out-of-range lengths (e.g. from a desynced stream)
     * into a clean {@link IOException} instead of {@link ArrayIndexOutOfBoundsException},
     * {@link NegativeArraySizeException}, or {@link OutOfMemoryError}.
     *
     * @param opCodeInt Raw opcode integer from the 8-byte frame header.
     * @param len       Raw payload length from the 8-byte frame header.
     * @return The validated {@link Packet.OpCode}.
     * @throws IOException If the opcode is unknown or {@code len} is negative / exceeds {@link #MAX_FRAME_SIZE}.
     */
    protected static Packet.OpCode validateFrameHeader(int opCodeInt, int len) throws IOException
    {
        Packet.OpCode[] values = Packet.OpCode.values();
        if(opCodeInt < 0 || opCodeInt >= values.length)
            throw new IOException("Invalid IPC opcode: " + opCodeInt);
        if(len < 0 || len > MAX_FRAME_SIZE)
            throw new IOException("Invalid IPC frame length: " + len);
        return values[opCodeInt];
    }

    /**
     * Generates a nonce.
     *
     * @return A random {@link UUID}.
     */
    private static String generateNonce()
    {
        return UUID.randomUUID().toString();
    }

    public PipeStatus getStatus()
    {
        return status;
    }

    public void setStatus(PipeStatus status)
    {
        this.status = status;
    }

    public void setListener(IPCListener listener)
    {
        this.listener = listener;
    }

    public abstract void close() throws IOException;

    public DiscordBuild getDiscordBuild()
    {
        return build;
    }

    public User getCurrentUser()
    {
        return currentUser;
    }

    // a list of system property keys to get IPC file from different unix systems.
    private final static String[] unixPaths = {"XDG_RUNTIME_DIR","TMPDIR","TMP","TEMP"};

    /**
     * Finds the IPC location in the current system.
     *
     * @param i Index to try getting the IPC at.
     *
     * @return The IPC location.
     */
    private static String getPipeLocation(int i, String unixSubpath)
    {
        if(IS_ON_WINDOWS)
            return "\\\\.\\pipe\\discord-ipc-"+i;
        String tmppath = null;
        for(String str : unixPaths)
        {
            tmppath = System.getenv(str);
            if(tmppath != null)
                break;
        }
        if(tmppath == null)
            tmppath = "/tmp";
        return tmppath + unixSubpath + "/discord-ipc-" + i;
    }
}
