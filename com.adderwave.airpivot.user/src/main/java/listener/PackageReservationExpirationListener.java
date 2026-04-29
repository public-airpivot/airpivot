package listener;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.connection.Message;
import org.springframework.data.redis.listener.KeyExpirationEventMessageListener;
import org.springframework.data.redis.listener.RedisMessageListenerContainer;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.adderwave.airpivot.user.service.PackageReservationService;


@Component
public class PackageReservationExpirationListener extends KeyExpirationEventMessageListener{

	private final PackageReservationService service;
	private final String redisKeyPrefix;
	
	public PackageReservationExpirationListener(
            RedisMessageListenerContainer listenerContainer,
            PackageReservationService service,
            @Value("${app.package.redis-key-prefix:hold:package-reservation:}") String redisKeyPrefix) {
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
		
		Long reservationId = Long.parseLong(expiredKey.replace(redisKeyPrefix, ""));
		service.autoCancelByExpiration(reservationId);
	}
}
