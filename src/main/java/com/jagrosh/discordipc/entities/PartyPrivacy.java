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
 * Constants representing Discord Rich Presence party privacy levels.
 */
public enum PartyPrivacy
{
    /**
     * Private party (invite / ask-to-join only).
     */
    PRIVATE(0),

    /**
     * Public party.
     */
    PUBLIC(1);

    private final int id;

    PartyPrivacy(int id)
    {
        this.id = id;
    }

    /**
     * Gets the Discord integer ID for this party privacy level.
     *
     * @return The Discord party privacy ID.
     */
    public int getId()
    {
        return id;
    }

    /**
     * Looks up a {@link PartyPrivacy} by its Discord integer ID.
     *
     * @param id The integer ID.
     * @return The matching {@link PartyPrivacy}, or {@link #PUBLIC} if unknown.
     */
    public static PartyPrivacy from(int id)
    {
        for(PartyPrivacy value : values())
        {
            if(value.id == id)
                return value;
        }
        return PUBLIC;
    }
}
