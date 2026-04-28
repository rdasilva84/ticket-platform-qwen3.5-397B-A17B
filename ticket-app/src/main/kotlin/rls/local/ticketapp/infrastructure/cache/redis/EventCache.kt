package rls.local.ticketapp.infrastructure.cache.redis

import org.springframework.data.redis.core.RedisTemplate
import org.springframework.stereotype.Component
import rls.local.ticketapp.domain.model.Event
import java.time.Duration

@Component
class EventCache(
    private val redisTemplate: RedisTemplate<String, Any>,
) {
    private val TTL = Duration.ofMinutes(5)

    fun get(eventId: String): Event? {
        val key = "event:$eventId"
        return redisTemplate.opsForValue().get(key) as? Event
    }

    fun set(event: Event) {
        val key = "event:${event.id.value}"
        redisTemplate.opsForValue().set(key, event, TTL)
    }

    fun delete(eventId: String) {
        val key = "event:$eventId"
        redisTemplate.delete(key)
    }

    fun invalidateAll() {
        val keys = redisTemplate.keys("event:*")
        keys?.let { redisTemplate.delete(it) }
    }
}
