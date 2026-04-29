package listener;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.connection.Message;
import org.springframework.data.redis.listener.KeyExpirationEventMessageListener;
import org.springframework.data.redis.listener.RedisMessageListenerContainer;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.adderwave.airpivot.api.ktx.service.KtxService;

@Component
public class KtxReservationExpirationListener extends KeyExpirationEventMessageListener {
	
	private final KtxService service;
	private final String redisKeyPrefix;
	
	public KtxReservationExpirationListener(
            RedisMessageListenerContainer listenerContainer,
            KtxService service,
            @Value("${app.ktx.redis-key-prefix:hold:ktx:}") String redisKeyPrefix) {
        super(listenerContainer);
        this.service = service;
        this.redisKeyPrefix = redisKeyPrefix;
    }
	
	@Override
	@Transactional
	public void onMessage(Message message, byte[] pattern) {
		String expiredKey = message.toString();
		
		if(!expiredKey.startsWith(redisKeyPrefix)) {
			return;
		}
		
		String saveId = expiredKey.replace(redisKeyPrefix, "");
		
		service.autoCancelByExpiration(saveId);
	}
}