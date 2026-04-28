package rls.local.paymentprocessor.infrastructure.cache.redis

import org.springframework.data.redis.core.RedisTemplate
import org.springframework.stereotype.Component
import rls.local.paymentprocessor.domain.model.Payment
import java.time.Duration

@Component
class PaymentCache(
    private val redisTemplate: RedisTemplate<String, Any>,
) {
    private val TTL = Duration.ofMinutes(5)

    fun get(paymentId: String): Payment? {
        val key = "payment:$paymentId"
        return redisTemplate.opsForValue().get(key) as? Payment
    }

    fun set(payment: Payment) {
        val key = "payment:${payment.id.value}"
        redisTemplate.opsForValue().set(key, payment, TTL)
    }

    fun delete(paymentId: String) {
        val key = "payment:$paymentId"
        redisTemplate.delete(key)
    }

    fun invalidateAll() {
        val keys = redisTemplate.keys("payment:*")
        keys?.let { redisTemplate.delete(it) }
    }
}
