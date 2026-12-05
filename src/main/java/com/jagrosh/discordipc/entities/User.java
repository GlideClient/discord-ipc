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

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * A encapsulation of a Discord User's data provided when a
 * {@link com.jagrosh.discordipc.IPCListener IPCListener} fires
 * {@link com.jagrosh.discordipc.IPCListener#onActivityJoinRequest(com.jagrosh.discordipc.IPCClient, String, User)
 * onActivityJoinRequest}.
 *
 * @author John Grosh (john.a.grosh@gmail.com)
 */
public class User
{
    private static final Logger LOGGER = LoggerFactory.getLogger(User.class);
    private final String name;
    private final String globalName;
    private final String discriminator;
    private final long id;
    private final String avatar;

    /**
     * Constructs a new {@link User}.<br>
     * Only implemented internally.
     * @param name user's name
     * @param discriminator user's discrim
     * @param id user's id
     * @param avatar user's avatar hash, or {@code null} if they have no avatar
     */
    public User(String name, String discriminator, long id, String avatar)
    {
        this(name, null, discriminator, id, avatar);
    }

    /**
     * Constructs a new {@link User}.<br>
     * Only implemented internally.
     * @param name user's username
     * @param globalName user's global display name, or {@code null} if not set
     * @param discriminator user's discrim (or {@code "0"} for Pomelo accounts)
     * @param id user's id
     * @param avatar user's avatar hash, or {@code null} if they have no avatar
     */
    public User(String name, String globalName, String discriminator, long id, String avatar)
    {
        this.name = name;
        this.globalName = globalName;
        this.discriminator = discriminator;
        this.id = id;
        this.avatar = avatar;
    }

    /**
     * Gets the Users account name.
     *
     * @return The Users account name.
     */
    public String getName()
    {
        return name;
    }

    /**
     * Gets the Users global display name, or {@code null} if not set.
     *
     * @return The Users global display name, or {@code null}.
     */
    public String getGlobalName()
    {
        return globalName;
    }

    /**
     * Gets the Users global display name if set and non-empty, otherwise falls back to {@link #getName()}.
     *
     * @return The Users effective display name.
     */
    public String getEffectiveName()
    {
        return (globalName != null && !globalName.isEmpty()) ? globalName : name;
    }

    /**
     * Gets the Users discriminator.
     *
     * @return The Users discriminator.
     */
    public String getDiscriminator()
    {
        return discriminator;
    }

    /**
     * Gets the Users Snowflake ID as a {@code long}.
     *
     * @return The Users Snowflake ID as a {@code long}.
     */
    public long getIdLong()
    {
        return id;
    }

    /**
     * Gets the Users Snowflake ID as a {@code String}.
     *
     * @return The Users Snowflake ID as a {@code String}.
     */
    public String getId()
    {
        return Long.toString(id);
    }

    /**
     * Gets the Users avatar ID.
     *
     * @return The Users avatar ID.
     */
    public String getAvatarId()
    {
        return avatar;
    }

    /**
     * Gets the Users avatar URL.
     *
     * @return The Users avatar URL.
     */
    public String getAvatarUrl()
    {
        return getAvatarId() == null ? null : "https://cdn.discordapp.com/avatars/" + getId() + "/" + getAvatarId()
            + (getAvatarId().startsWith("a_") ? ".gif" : ".png");
    }

    /**
     * Gets the Users {@link DefaultAvatar} index ({@code 0-5} for modern accounts, {@code 0-4} for legacy discriminators).
     *
     * @return The Users default avatar index.
     */
    private int getDefaultAvatarIndex()
    {
        if("0".equals(getDiscriminator()))
            return (int) ((getIdLong() >>> 22) % DefaultAvatar.values().length);
        return Integer.parseInt(getDiscriminator()) % 5;
    }

    /**
     * Gets the Users {@link DefaultAvatar} avatar ID.
     *
     * @return The Users {@link DefaultAvatar} avatar ID.
     */
    public String getDefaultAvatarId()
    {
        return DefaultAvatar.values()[getDefaultAvatarIndex()].toString();
    }

    /**
     * Gets the Users {@link DefaultAvatar} avatar URL.
     *
     * @return Always {@code null}; use {@link #getEmbedAvatarUrl()} instead.
     * @deprecated Legacy {@code discordapp.com/assets/<hash>.png} default avatar URLs are deprecated.
     *             Use {@link #getEmbedAvatarUrl()} instead.
     */
    @Deprecated
    public String getDefaultAvatarUrl()
    {
        LOGGER.error("User#getDefaultAvatarUrl() is deprecated and uses legacy Discord asset URLs; use User#getEmbedAvatarUrl() instead.");
        return null;
    }

    /**
     * Gets the Users default Discord embed avatar URL ({@code https://cdn.discordapp.com/embed/avatars/<index>.png}).
     *
     * @return The Users default embed avatar URL.
     */
    public String getEmbedAvatarUrl()
    {
        return "https://cdn.discordapp.com/embed/avatars/" + getDefaultAvatarIndex() + ".png";
    }

    /**
     * Gets the Users avatar URL, or their {@link #getEmbedAvatarUrl()} if they
     * do not have a custom avatar set on their account.
     *
     * @return The Users effective avatar URL.
     */
    public String getEffectiveAvatarUrl()
    {
        return getAvatarUrl() == null ? getEmbedAvatarUrl() : getAvatarUrl();
    }

    /**
     * Gets whether or not this User is a bot.<p>
     *
     * While, at the time of writing this documentation, bots cannot
     * use Rich Presence features, there may be a time in the future
     * where they have such an ability.
     *
     * @return False
     */
    public boolean isBot()
    {
        return false; //bots cannot use RPC
    }

    /**
     * Gets the User as a discord formatted mention.<p>
     *
     * {@code <@SNOWFLAKE_ID> }
     *
     * @return A discord formatted mention of this User.
     */
    public String getAsMention()
    {
        return "<@" + id + '>';
    }
    
    @Override
    public boolean equals(Object o)
    {
        if (!(o instanceof User))
            return false;
        User oUser = (User) o;
        return this == oUser || this.id == oUser.id;
    }
    
    @Override
    public int hashCode()
    {
        return Long.hashCode(id);
    }

    @Override
    public String toString()
    {
        return "U:" + getName() + '(' + id + ')';
    }

    /**
     * Constants representing one of five different
     * default avatars a {@link User} can have.
     */
    public enum DefaultAvatar
    {
        BLURPLE("6debd47ed13483642cf09e832ed0bc1b"),
        GREY("322c936a8c8be1b803cd94861bdfa868"),
        GREEN("dd4dbc0016779df1378e7812eabaa04d"),
        ORANGE("0e291f67c9274a1abdddeb3fd919cbaa"),
        RED("1cbd08c76f8af6dddce02c5138971129"),
        PINK("1b3106e166c99cc64682");

        private final String text;

        DefaultAvatar(String text)
        {
            this.text = text;
        }

        @Override
        public String toString()
        {
            return text;
        }
    }
}
