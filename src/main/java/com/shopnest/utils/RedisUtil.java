package com.shopnest.utils;

import redis.clients.jedis.Jedis;
import redis.clients.jedis.JedisPool;

public class RedisUtil {

    private static final JedisPool pool = new JedisPool("localhost", 6379);

    public static Jedis getJedis() {
        return pool.getResource();
    }

    // Optional: safe shutdown for app stop
    public static void closePool() {
        if (pool != null) {
            pool.close();
        }
    }
}