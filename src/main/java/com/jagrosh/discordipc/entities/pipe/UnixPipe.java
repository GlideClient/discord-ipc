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
import com.jagrosh.discordipc.entities.Callback;
import com.jagrosh.discordipc.entities.Packet;
import org.json.JSONException;
import org.json.JSONObject;
import org.newsclub.net.unix.AFUNIXSocket;
import org.newsclub.net.unix.AFUNIXSocketAddress;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.DataInputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Paths;
import java.util.Map;

public class UnixPipe extends Pipe
{

    private static final Logger LOGGER = LoggerFactory.getLogger(UnixPipe.class);
    private final AFUNIXSocket socket;
    private final DataInputStream in;
    private final OutputStream out;

    UnixPipe(IPCClient ipcClient, Map<String, Callback> callbacks, String location) throws IOException
    {
        super(ipcClient, callbacks);

        socket = AFUNIXSocket.newInstance();
        try
        {
            socket.connect(AFUNIXSocketAddress.of(Paths.get(location)));
            in = new DataInputStream(socket.getInputStream());
            out = socket.getOutputStream();
        }
        catch(IOException ex)
        {
            try {
                socket.close();
            } catch(IOException ignored) {}
            throw ex;
        }
    }

    @Override
    public Packet read() throws IOException, JSONException
    {
        if(status == PipeStatus.DISCONNECTED)
            throw new IOException("Disconnected!");

        if(status == PipeStatus.CLOSED)
            return new Packet(Packet.OpCode.CLOSE, null);

        Packet.OpCode op;
        byte[] d;
        try
        {
            // Read the op and length. Both are signed ints
            int opCodeInt = Integer.reverseBytes(in.readInt());
            int len = Integer.reverseBytes(in.readInt());
            op = validateFrameHeader(opCodeInt, len);
            d = new byte[len];
            in.readFully(d);
        }
        catch(IOException ex)
        {
            if(status == PipeStatus.CLOSED)
                return new Packet(Packet.OpCode.CLOSE, null);
            throw ex;
        }

        Packet p = new Packet(op, new JSONObject(new String(d, StandardCharsets.UTF_8)));
        LOGGER.debug(String.format("Received packet: %s", p.toString()));
        if(listener != null)
            listener.onPacketReceived(ipcClient, p);
        return p;
    }

    @Override
    public void write(byte[] b) throws IOException
    {
        out.write(b);
        out.flush();
    }

    @Override
    public void close() throws IOException
    {
        LOGGER.debug("Closing IPC pipe...");
        if(status == PipeStatus.CONNECTED)
        {
            status = PipeStatus.CLOSING;
            send(Packet.OpCode.CLOSE, new JSONObject(), null);
            status = PipeStatus.CLOSED;
        }
        else if(status != PipeStatus.DISCONNECTED)
        {
            status = PipeStatus.CLOSED;
        }
        socket.close();
    }
}
