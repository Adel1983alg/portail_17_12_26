package dz.ba.portail.service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Service;

import dz.ba.portail.model.CacheKey;

@Service
public class ReferentialCache {

    private final Map<CacheKey, List<?>> cache = new ConcurrentHashMap<>();

    public <T> void load(CacheKey key, List<T> data) {
        cache.put(key, new ArrayList<>(data));
    }

    @SuppressWarnings("unchecked")
    public <T> List<T> get(CacheKey key) {
        return (List<T>) cache.getOrDefault(key, Collections.emptyList());
    }
    
    @SuppressWarnings("unchecked")
    public <T> List<T> get(CacheKey key, Class<T> type) {
        return (List<T>) cache.getOrDefault(key, Collections.emptyList());
    }

    public void evict(CacheKey key) {
        cache.remove(key);
    }

    public void evictAll() {
        cache.clear();
    }
    
 // ══════════════════════════════════════════════════════════════════════
 // POINT 3 — ReferentialCache.java : ajouter méthode isLoaded()
 // ══════════════════════════════════════════════════════════════════════
  
 // Dans ReferentialCache.java — ajouter cette méthode :
 public boolean isLoaded(CacheKey key) {
     List<?> data = cache.get(key);
     return data != null && !data.isEmpty();
 }
  
 // Usage possible si vous voulez un test rapide sans reload :
 // if (!referentialCache.isLoaded(CacheKey.BANK)) { referentialCacheLoader.reload(CacheKey.BANK); }
}