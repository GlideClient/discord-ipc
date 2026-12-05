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

import java.time.OffsetDateTime;
import java.util.Objects;
import org.json.JSONArray;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * An encapsulation of all data needed to properly construct a JSON RichPresence payload.
 *
 * <p>These can be built using {@link RichPresence.Builder}.
 *
 * @author John Grosh (john.a.grosh@gmail.com)
 */
public class RichPresence
{
    private static final Logger LOGGER = LoggerFactory.getLogger(RichPresence.class);
    private final ActivityType activityType;
    private final StatusDisplayType statusDisplayType;
    private final String name;
    private final String state;
    private final String stateUrl;
    private final String details;
    private final String detailsUrl;
    private final OffsetDateTime startTimestamp;
    private final OffsetDateTime endTimestamp;
    private final String largeImageKey;
    private final String largeImageText;
    private final String largeImageUrl;
    private final String smallImageKey;
    private final String smallImageText;
    private final String smallImageUrl;
    private final String inviteCoverImage;
    private final String partyId;
    private final int partySize;
    private final int partyMax;
    private final PartyPrivacy partyPrivacy;
    private final String matchSecret;
    private final String joinSecret;
    private final String spectateSecret;
    private final boolean instance;
    private final String buttonLabel1;
    private final String buttonUrl1;
    private final String buttonLabel2;
    private final String buttonUrl2;
    
    public RichPresence(String state, String details, OffsetDateTime startTimestamp, OffsetDateTime endTimestamp, 
            String largeImageKey, String largeImageText, String smallImageKey, String smallImageText, 
            String partyId, int partySize, int partyMax, String matchSecret, String joinSecret, 
            String spectateSecret, boolean instance)
    {
        this(null, null, state, details, startTimestamp, endTimestamp, largeImageKey, largeImageText,
                smallImageKey, smallImageText, partyId, partySize, partyMax, null, matchSecret,
                joinSecret, spectateSecret, instance, null, null, null, null);
    }

    public RichPresence(String state, String details, OffsetDateTime startTimestamp, OffsetDateTime endTimestamp, 
            String largeImageKey, String largeImageText, String smallImageKey, String smallImageText, 
            String partyId, int partySize, int partyMax, String matchSecret, String joinSecret, 
            String spectateSecret, boolean instance, String buttonLabel1, String buttonUrl1,
            String buttonLabel2, String buttonUrl2)
    {
        this(null, null, state, details, startTimestamp, endTimestamp, largeImageKey, largeImageText,
                smallImageKey, smallImageText, partyId, partySize, partyMax, null, matchSecret,
                joinSecret, spectateSecret, instance, buttonLabel1, buttonUrl1, buttonLabel2, buttonUrl2);
    }

    public RichPresence(ActivityType activityType, StatusDisplayType statusDisplayType,
            String state, String details, OffsetDateTime startTimestamp, OffsetDateTime endTimestamp,
            String largeImageKey, String largeImageText, String smallImageKey, String smallImageText,
            String partyId, int partySize, int partyMax, PartyPrivacy partyPrivacy,
            String matchSecret, String joinSecret, String spectateSecret, boolean instance,
            String buttonLabel1, String buttonUrl1, String buttonLabel2, String buttonUrl2)
    {
        this(activityType, statusDisplayType, null, state, null, details, null,
                startTimestamp, endTimestamp, largeImageKey, largeImageText, null,
                smallImageKey, smallImageText, null, null, partyId, partySize, partyMax,
                partyPrivacy, matchSecret, joinSecret, spectateSecret, instance,
                buttonLabel1, buttonUrl1, buttonLabel2, buttonUrl2);
    }

    public RichPresence(ActivityType activityType, StatusDisplayType statusDisplayType,
            String name, String state, String stateUrl, String details, String detailsUrl,
            OffsetDateTime startTimestamp, OffsetDateTime endTimestamp,
            String largeImageKey, String largeImageText, String largeImageUrl,
            String smallImageKey, String smallImageText, String smallImageUrl,
            String inviteCoverImage, String partyId, int partySize, int partyMax,
            PartyPrivacy partyPrivacy, String matchSecret, String joinSecret,
            String spectateSecret, boolean instance, String buttonLabel1, String buttonUrl1,
            String buttonLabel2, String buttonUrl2)
    {
        this.activityType = activityType;
        this.statusDisplayType = statusDisplayType;
        this.name = name;
        this.state = state;
        this.stateUrl = stateUrl;
        this.details = details;
        this.detailsUrl = detailsUrl;
        this.startTimestamp = startTimestamp;
        this.endTimestamp = endTimestamp;
        this.largeImageKey = largeImageKey;
        this.largeImageText = largeImageText;
        this.largeImageUrl = largeImageUrl;
        this.smallImageKey = smallImageKey;
        this.smallImageText = smallImageText;
        this.smallImageUrl = smallImageUrl;
        this.inviteCoverImage = inviteCoverImage;
        this.partyId = partyId;
        this.partySize = partySize;
        this.partyMax = partyMax;
        this.partyPrivacy = partyPrivacy;
        this.matchSecret = matchSecret;
        this.joinSecret = joinSecret;
        this.spectateSecret = spectateSecret;
        this.instance = instance;
        this.buttonLabel1 = buttonLabel1;
        this.buttonUrl1 = buttonUrl1;
        this.buttonLabel2 = buttonLabel2;
        this.buttonUrl2 = buttonUrl2;
    }

    /**
     * Constructs a {@link JSONObject} representing a payload to send to discord
     * to update a user's Rich Presence.
     *
     * <p>This is purely internal, and should not ever need to be called outside of
     * the library.
     *
     * @return A JSONObject payload for updating a user's Rich Presence.
     */
    public JSONObject toJson()
    {
        JSONObject timestamps = new JSONObject()
                .put("start", startTimestamp == null ? null : startTimestamp.toEpochSecond())
                .put("end", endTimestamp == null ? null : endTimestamp.toEpochSecond());

        JSONObject assets = new JSONObject()
                .put("large_image", largeImageKey)
                .put("large_text", largeImageText)
                .put("large_url", largeImageUrl)
                .put("small_image", smallImageKey)
                .put("small_text", smallImageText)
                .put("small_url", smallImageUrl)
                .put("invite_cover_image", inviteCoverImage);

        JSONObject secrets = new JSONObject()
                .put("join", joinSecret)
                .put("spectate", spectateSecret)
                .put("match", matchSecret);

        JSONArray buttons = new JSONArray();
        if(buttonLabel1 != null && buttonUrl1 != null)
        {
            buttons.put(new JSONObject()
                    .put("label", buttonLabel1)
                    .put("url", buttonUrl1));
        }
        if(buttonLabel2 != null && buttonUrl2 != null)
        {
            buttons.put(new JSONObject()
                    .put("label", buttonLabel2)
                    .put("url", buttonUrl2));
        }

        JSONObject party = null;
        if(partyId != null)
        {
            party = new JSONObject()
                    .put("id", partyId)
                    .put("size", new JSONArray().put(partySize).put(partyMax));
            if(partyPrivacy != null)
                party.put("privacy", partyPrivacy.getId());
        }

        JSONObject payload = new JSONObject()
                .put("name", name)
                .put("state", state)
                .put("state_url", stateUrl)
                .put("details", details)
                .put("details_url", detailsUrl)
                .put("party", party)
                .put("instance", instance);

        if(activityType != null)
            payload.put("type", activityType.getId());

        if(statusDisplayType != null)
            payload.put("status_display_type", statusDisplayType.getId());

        if(timestamps.length() > 0)
            payload.put("timestamps", timestamps);

        if(assets.length() > 0)
            payload.put("assets", assets);

        if(buttons.length() > 0)
            payload.put("buttons", buttons);
        else if(secrets.length() > 0)
            payload.put("secrets", secrets);

        return payload;
    }

    @Override
    public boolean equals(Object o)
    {
        if(!(o instanceof RichPresence))
            return false;
        RichPresence other = (RichPresence) o;
        return this == other || (
                activityType == other.activityType &&
                statusDisplayType == other.statusDisplayType &&
                Objects.equals(name, other.name) &&
                Objects.equals(state, other.state) &&
                Objects.equals(stateUrl, other.stateUrl) &&
                Objects.equals(details, other.details) &&
                Objects.equals(detailsUrl, other.detailsUrl) &&
                Objects.equals(startTimestamp, other.startTimestamp) &&
                Objects.equals(endTimestamp, other.endTimestamp) &&
                Objects.equals(largeImageKey, other.largeImageKey) &&
                Objects.equals(largeImageText, other.largeImageText) &&
                Objects.equals(largeImageUrl, other.largeImageUrl) &&
                Objects.equals(smallImageKey, other.smallImageKey) &&
                Objects.equals(smallImageText, other.smallImageText) &&
                Objects.equals(smallImageUrl, other.smallImageUrl) &&
                Objects.equals(inviteCoverImage, other.inviteCoverImage) &&
                Objects.equals(partyId, other.partyId) &&
                partySize == other.partySize &&
                partyMax == other.partyMax &&
                partyPrivacy == other.partyPrivacy &&
                Objects.equals(matchSecret, other.matchSecret) &&
                Objects.equals(joinSecret, other.joinSecret) &&
                Objects.equals(spectateSecret, other.spectateSecret) &&
                instance == other.instance &&
                Objects.equals(buttonLabel1, other.buttonLabel1) &&
                Objects.equals(buttonUrl1, other.buttonUrl1) &&
                Objects.equals(buttonLabel2, other.buttonLabel2) &&
                Objects.equals(buttonUrl2, other.buttonUrl2)
        );
    }

    @Override
    public int hashCode()
    {
        return Objects.hash(activityType, statusDisplayType, name, state, stateUrl, details, detailsUrl,
                startTimestamp, endTimestamp, largeImageKey, largeImageText, largeImageUrl,
                smallImageKey, smallImageText, smallImageUrl, inviteCoverImage,
                partyId, partySize, partyMax, partyPrivacy, matchSecret, joinSecret, spectateSecret,
                instance, buttonLabel1, buttonUrl1, buttonLabel2, buttonUrl2);
    }

    /**
     * A chain builder for a {@link RichPresence} object.
     *
     * <p>An accurate description of each field and it's functions can be found
     * <a href="https://discordapp.com/developers/docs/rich-presence/how-to#updating-presence-update-presence-payload-fields">here</a>
     */
    public static class Builder
    {
        private ActivityType activityType;
        private StatusDisplayType statusDisplayType;
        private String name;
        private String state;
        private String stateUrl;
        private String details;
        private String detailsUrl;
        private OffsetDateTime startTimestamp;
        private OffsetDateTime endTimestamp;
        private String largeImageKey;
        private String largeImageText;
        private String largeImageUrl;
        private String smallImageKey;
        private String smallImageText;
        private String smallImageUrl;
        private String inviteCoverImage;
        private String partyId;
        private int partySize;
        private int partyMax;
        private PartyPrivacy partyPrivacy;
        private String matchSecret;
        private String joinSecret;
        private String spectateSecret;
        private boolean instance;
        private String buttonLabel1;
        private String buttonUrl1;
        private String buttonLabel2;
        private String buttonUrl2;

        /**
         * Builds the {@link RichPresence} from the current state of this builder.
         *
         * @return The RichPresence built.
         */
        public RichPresence build()
        {
            return new RichPresence(activityType, statusDisplayType, name, state, stateUrl, details, detailsUrl,
                    startTimestamp, endTimestamp, largeImageKey, largeImageText, largeImageUrl,
                    smallImageKey, smallImageText, smallImageUrl, inviteCoverImage,
                    partyId, partySize, partyMax, partyPrivacy, matchSecret, joinSecret,
                    spectateSecret, instance, buttonLabel1, buttonUrl1, buttonLabel2, buttonUrl2);
        }

        /**
         * Sets the {@link ActivityType} for the user's current activity.
         *
         * @param activityType The {@link ActivityType} to display, or {@code null} for Discord's default.
         *
         * @return This Builder.
         */
        public Builder setActivityType(ActivityType activityType)
        {
            if(activityType != null && activityType.isUnsupportedInRpc())
            {
                LOGGER.warn("ActivityType.{} is generally unsupported over local Discord RPC and may be ignored or rejected. " +
                        "See https://docs.discord.com/developers/events/gateway-events#activity-object-activity-types", activityType);
            }
            this.activityType = activityType;
            return this;
        }

        /**
         * Sets the {@link StatusDisplayType} controlling which field is shown in the user's Discord status text.
         *
         * @param statusDisplayType The {@link StatusDisplayType}, or {@code null} for Discord's default.
         *
         * @return This Builder.
         */
        public Builder setStatusDisplayType(StatusDisplayType statusDisplayType)
        {
            this.statusDisplayType = statusDisplayType;
            return this;
        }

        /**
         * Sets an optional custom activity name override (where supported by Discord).
         *
         * @param name The custom activity name, or {@code null} to use the application's registered name.
         *
         * @return This Builder.
         */
        public Builder setName(String name)
        {
            this.name = name;
            return this;
        }

        /**
         * Sets the state of the user's current party.
         *
         * @param state The state of the user's current party.
         *
         * @return This Builder.
         */
        public Builder setState(String state)
        {
            this.state = state;
            return this;
        }

        /**
         * Sets a clickable URL for the {@code state} text (max 256 characters).
         *
         * @param stateUrl The URL to open when the state text is clicked, or {@code null}.
         *
         * @return This Builder.
         */
        public Builder setStateUrl(String stateUrl)
        {
            this.stateUrl = stateUrl;
            return this;
        }

        /**
         * Sets details of what the player is currently doing.
         *
         * @param details The details of what the player is currently doing.
         *
         * @return This Builder.
         */
        public Builder setDetails(String details)
        {
            this.details = details;
            return this;
        }

        /**
         * Sets a clickable URL for the {@code details} text (max 256 characters).
         *
         * @param detailsUrl The URL to open when the details text is clicked, or {@code null}.
         *
         * @return This Builder.
         */
        public Builder setDetailsUrl(String detailsUrl)
        {
            this.detailsUrl = detailsUrl;
            return this;
        }

        /**
         * Sets the time that the player started a match or activity.
         *
         * @param startTimestamp The time the player started a match or activity.
         *
         * @return This Builder.
         */
        public Builder setStartTimestamp(OffsetDateTime startTimestamp)
        {
            this.startTimestamp = startTimestamp;
            return this;
        }

        /**
         * Sets the time that the player's current activity will end.
         *
         * @param endTimestamp The time the player's activity will end.
         *
         * @return This Builder.
         */
        public Builder setEndTimestamp(OffsetDateTime endTimestamp)
        {
            this.endTimestamp = endTimestamp;
            return this;
        }

        /**
         * Sets the key (or external {@code https://} URL) for the large profile artwork, as well as
         * the text tooltip shown when a cursor hovers over it.
         *
         * <p>Asset keys can be configured in the <a href="https://discord.com/developers/applications/me">applications</a>
         * page on the Discord website, or you may pass a direct external image URL.
         *
         * @param largeImageKey A key or external URL for the large image to display.
         * @param largeImageText Text displayed when a cursor hovers over the large image.
         *
         * @return This Builder.
         */
        public Builder setLargeImage(String largeImageKey, String largeImageText)
        {
            this.largeImageKey = largeImageKey;
            this.largeImageText = largeImageText;
            return this;
        }

        /**
         * Sets the key (or external {@code https://} URL), hover tooltip, and clickable URL for the large profile artwork.
         *
         * @param largeImageKey A key or external URL for the large image to display.
         * @param largeImageText Text displayed when a cursor hovers over the large image.
         * @param largeImageUrl URL opened when the large image is clicked (max 256 characters), or {@code null}.
         *
         * @return This Builder.
         */
        public Builder setLargeImage(String largeImageKey, String largeImageText, String largeImageUrl)
        {
            this.largeImageKey = largeImageKey;
            this.largeImageText = largeImageText;
            this.largeImageUrl = largeImageUrl;
            return this;
        }

        /**
         * Sets a clickable URL for the large profile artwork (max 256 characters).
         *
         * @param largeImageUrl URL opened when the large image is clicked, or {@code null}.
         *
         * @return This Builder.
         */
        public Builder setLargeImageUrl(String largeImageUrl)
        {
            this.largeImageUrl = largeImageUrl;
            return this;
        }

        /**
         * Sets the key (or external {@code https://} URL) for the large profile artwork.
         *
         * <p>Asset keys can be configured in the <a href="https://discord.com/developers/applications/me">applications</a>
         * page on the Discord website, or you may pass a direct external image URL.
         *
         * @param largeImageKey A key or external URL for the large image to display.
         *
         * @return This Builder.
         */
        public Builder setLargeImage(String largeImageKey)
        {
            return setLargeImage(largeImageKey, null);
        }

        /**
         * Sets the key (or external {@code https://} URL) for the small profile artwork, as well as
         * the text tooltip shown when a cursor hovers over it.
         *
         * <p>Asset keys can be configured in the <a href="https://discord.com/developers/applications/me">applications</a>
         * page on the Discord website, or you may pass a direct external image URL.
         *
         * @param smallImageKey A key or external URL for the small image to display.
         * @param smallImageText Text displayed when a cursor hovers over the small image.
         *
         * @return This Builder.
         */
        public Builder setSmallImage(String smallImageKey, String smallImageText)
        {
            this.smallImageKey = smallImageKey;
            this.smallImageText = smallImageText;
            return this;
        }

        /**
         * Sets the key (or external {@code https://} URL), hover tooltip, and clickable URL for the small profile artwork.
         *
         * @param smallImageKey A key or external URL for the small image to display.
         * @param smallImageText Text displayed when a cursor hovers over the small image.
         * @param smallImageUrl URL opened when the small image is clicked (max 256 characters), or {@code null}.
         *
         * @return This Builder.
         */
        public Builder setSmallImage(String smallImageKey, String smallImageText, String smallImageUrl)
        {
            this.smallImageKey = smallImageKey;
            this.smallImageText = smallImageText;
            this.smallImageUrl = smallImageUrl;
            return this;
        }

        /**
         * Sets a clickable URL for the small profile artwork (max 256 characters).
         *
         * @param smallImageUrl URL opened when the small image is clicked, or {@code null}.
         *
         * @return This Builder.
         */
        public Builder setSmallImageUrl(String smallImageUrl)
        {
            this.smallImageUrl = smallImageUrl;
            return this;
        }

        /**
         * Sets the key (or external {@code https://} URL) for the small profile artwork.
         *
         * <p>Asset keys can be configured in the <a href="https://discord.com/developers/applications/me">applications</a>
         * page on the Discord website, or you may pass a direct external image URL.
         *
         * @param smallImageKey A key or external URL for the small image to display.
         *
         * @return This Builder.
         */
        public Builder setSmallImage(String smallImageKey)
        {
            return setSmallImage(smallImageKey, null);
        }

        /**
         * Sets an optional banner artwork key (or external {@code https://} URL) shown on Discord game invites.
         *
         * @param inviteCoverImage Asset key or external URL for the invite cover image, or {@code null}.
         *
         * @return This Builder.
         */
        public Builder setInviteCoverImage(String inviteCoverImage)
        {
            this.inviteCoverImage = inviteCoverImage;
            return this;
        }

        /**
         * Sets party configurations for a team, lobby, or other form of group.
         *
         * <p>The {@code partyId} is ID of the player's party.
         * <br>The {@code partySize} is the current size of the player's party.
         * <br>The {@code partyMax} is the maximum number of player's allowed in the party.
         *
         * @param partyId The ID of the player's party.
         * @param partySize The current size of the player's party.
         * @param partyMax The maximum number of player's allowed in the party.
         *
         * @return This Builder.
         */
        public Builder setParty(String partyId, int partySize, int partyMax)
        {
            return setParty(partyId, partySize, partyMax, null);
        }

        /**
         * Sets party configurations for a team, lobby, or other form of group, including {@link PartyPrivacy}.
         *
         * @param partyId The ID of the player's party.
         * @param partySize The current size of the player's party.
         * @param partyMax The maximum number of players allowed in the party.
         * @param partyPrivacy The {@link PartyPrivacy} of the party, or {@code null} to omit.
         *
         * @return This Builder.
         */
        public Builder setParty(String partyId, int partySize, int partyMax, PartyPrivacy partyPrivacy)
        {
            this.partyId = partyId;
            this.partySize = partySize;
            this.partyMax = partyMax;
            this.partyPrivacy = partyPrivacy;
            return this;
        }

        /**
         * Sets the unique hashed string for Spectate and Join.
         *
         * @param matchSecret The unique hashed string for Spectate and Join.
         *
         * @return This Builder.
         */
        public Builder setMatchSecret(String matchSecret)
        {
            this.matchSecret = matchSecret;
            return this;
        }

        /**
         * Sets the unique hashed string for chat invitations and Ask to Join.
         *
         * @param joinSecret The unique hashed string for chat invitations and Ask to Join.
         *
         * @return This Builder.
         */
        public Builder setJoinSecret(String joinSecret)
        {
            this.joinSecret = joinSecret;
            return this;
        }

        /**
         * Sets the unique hashed string for Spectate button.
         *
         * @param spectateSecret The unique hashed string for Spectate button.
         *
         * @return This Builder.
         */
        public Builder setSpectateSecret(String spectateSecret)
        {
            this.spectateSecret = spectateSecret;
            return this;
        }

        /**
         * Sets the first button's label and URL.
         * Labels longer than 32 characters are truncated.
         *
         * @param label The button's label.
         * @param url The button's URL.
         *
         * @return This Builder.
         */
        public Builder setButton1(String label, String url)
        {
            if(label != null && label.length() > 32)
                label = label.substring(0, 32);
            this.buttonLabel1 = label;
            this.buttonUrl1 = url;
            return this;
        }

        /**
         * Sets the second button's label and URL.
         * Labels longer than 32 characters are truncated.
         *
         * @param label The button's label.
         * @param url The button's URL.
         *
         * @return This Builder.
         */
        public Builder setButton2(String label, String url)
        {
            if(label != null && label.length() > 32)
                label = label.substring(0, 32);
            this.buttonLabel2 = label;
            this.buttonUrl2 = url;
            return this;
        }

        /**
         * Marks the {@link #setMatchSecret(String) matchSecret} as a game
         * session with a specific beginning and end.
         *
         * @param instance Whether or not the {@code matchSecret} is a game
         *                 with a specific beginning and end.
         *
         * @return This Builder.
         */
        public Builder setInstance(boolean instance)
        {
            this.instance = instance;
            return this;
        }
    }
}
