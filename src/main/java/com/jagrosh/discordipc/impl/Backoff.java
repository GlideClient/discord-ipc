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
package com.jagrosh.discordipc.impl;

import java.util.concurrent.ThreadLocalRandom;

/**
 * Exponential backoff calculator with jitter (modeled after the official Discord RPC SDK).
 */
public class Backoff
{
    private final long minAmount;
    private final long maxAmount;
    private long current;
    private int fails;

    /**
     * Creates a new {@link Backoff} instance.
     *
     * @param min The minimum backoff delay in milliseconds.
     * @param max The maximum backoff delay in milliseconds.
     */
    public Backoff(long min, long max)
    {
        this.minAmount = min;
        this.maxAmount = max;
        this.current = min;
        this.fails = 0;
    }

    /**
     * Resets the backoff state back to the initial minimum delay.
     */
    public synchronized void reset()
    {
        this.fails = 0;
        this.current = minAmount;
    }

    /**
     * Computes and advances to the next backoff delay in milliseconds.
     *
     * @return The next delay in milliseconds.
     */
    public synchronized long nextDelay()
    {
        fails++;
        double delay = current * 2.0 * ThreadLocalRandom.current().nextDouble();
        current = Math.min(current + (long) delay, maxAmount);
        return current;
    }
}
