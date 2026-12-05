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
 * Controls which field of a {@link RichPresence} activity is displayed in a user's
 * Discord status text (e.g. in member and friend lists).
 *
 * <p>See <a href="https://docs.discord.com/developers/events/gateway-events#activity-object-status-display-types">Discord Status Display Types</a>.
 */
public enum StatusDisplayType
{
    /**
     * Display the application's name (default).
     */
    NAME(0),

    /**
     * Display the activity's {@code state} field.
     */
    STATE(1),

    /**
     * Display the activity's {@code details} field.
     */
    DETAILS(2);

    private final int id;

    StatusDisplayType(int id)
    {
        this.id = id;
    }

    /**
     * Gets the Discord integer ID for this status display type.
     *
     * @return The Discord status display type ID.
     */
    public int getId()
    {
        return id;
    }

    /**
     * Looks up a {@link StatusDisplayType} by its Discord integer ID.
     *
     * @param id The integer ID.
     * @return The matching {@link StatusDisplayType}, or {@link #NAME} if unknown.
     */
    public static StatusDisplayType from(int id)
    {
        for(StatusDisplayType value : values())
        {
            if(value.id == id)
                return value;
        }
        return NAME;
    }
}
