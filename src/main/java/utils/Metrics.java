package utils;

import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;

public class Metrics {
    private Map<String, Long> counters = new ConcurrentHashMap<>();
    public void inc(String key) { counters.put(key, counters.getOrDefault(key, 0L) + 1); }
    public void add(String key, long val) { counters.put(key, counters.getOrDefault(key, 0L) + val); }
    public long get(String key) { return counters.getOrDefault(key, 0L); }
    public Map<String, Long> snapshot() { return new ConcurrentHashMap<>(counters); }
    public void reset() { counters.clear(); }
    public String toString() { return snapshot().toString(); }
}
