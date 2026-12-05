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
package com.jagrosh.discordipc.entities;

/**
 * Constants representing Discord Rich Presence activity types.
 *
 * <p>See <a href="https://docs.discord.com/developers/events/gateway-events#activity-object-activity-types">Discord Activity Types</a>
 * for details on which types are supported over local RPC.
 */
public enum ActivityType
{
    /**
     * "Playing {name}"
     */
    PLAYING(0),

    /**
     * "Streaming {details}"
     *
     * <p><b>Warning:</b> Not generally supported for local Rich Presence IPC and may be ignored or rejected by Discord.
     * See <a href="https://docs.discord.com/developers/events/gateway-events#activity-object-activity-types">Discord Activity Types</a>.
     */
    STREAMING(1),

    /**
     * "Listening to {name}"
     */
    LISTENING(2),

    /**
     * "Watching {name}"
     */
    WATCHING(3),

    /**
     * Custom status.
     *
     * <p><b>Warning:</b> Not supported for local Rich Presence IPC and may be ignored or rejected by Discord.
     * See <a href="https://docs.discord.com/developers/events/gateway-events#activity-object-activity-types">Discord Activity Types</a>.
     */
    CUSTOM(4),

    /**
     * "Competing in {name}"
     */
    COMPETING(5);

    private final int id;

    ActivityType(int id)
    {
        this.id = id;
    }

    /**
     * Gets the Discord integer ID for this activity type.
     *
     * @return The Discord activity type ID.
     */
    public int getId()
    {
        return id;
    }

    /**
     * Gets whether this activity type is known to be unsupported over local Discord RPC.
     *
     * @return {@code true} if {@link #STREAMING} or {@link #CUSTOM}.
     */
    public boolean isUnsupportedInRpc()
    {
        return this == STREAMING || this == CUSTOM;
    }

    /**
     * Looks up an {@link ActivityType} by its Discord integer ID.
     *
     * @param id The integer ID.
     * @return The matching {@link ActivityType}, or {@link #PLAYING} if unknown.
     */
    public static ActivityType from(int id)
    {
        for(ActivityType value : values())
        {
            if(value.id == id)
                return value;
        }
        return PLAYING;
    }
}
