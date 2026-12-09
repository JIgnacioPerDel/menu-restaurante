package com.menurestaurante.service;

import com.menurestaurante.model.RestaurantTable;
import com.menurestaurante.model.ServiceCallType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ServiceCallServiceTest {

    @Mock
    private TableService tableService;

    private MutableClock clock;
    private ServiceCallService service;

    @BeforeEach
    void setUp() {
        clock = new MutableClock(Instant.parse("2026-12-09T13:00:00Z"));
        service = new ServiceCallService(tableService, clock);
        RestaurantTable table = mock(RestaurantTable.class);
        when(table.getId()).thenReturn(7L);
        when(table.getName()).thenReturn("Mesa 7");
        when(tableService.getActiveByToken("t7")).thenReturn(table);
    }

    @Test
    void callingAgainKeepsTheOriginalTime() {
        service.call("t7", ServiceCallType.WAITER);
        clock.advance(Duration.ofMinutes(5));
        service.call("t7", ServiceCallType.WAITER);

        assertThat(service.findAll()).singleElement()
                .satisfies(call -> assertThat(call.createdAt()).isEqualTo(Instant.parse("2026-12-09T13:00:00Z")));
    }

    @Test
    void callsExpireAfterAnHour() {
        service.call("t7", ServiceCallType.BILL);
        clock.advance(ServiceCallService.EXPIRY.plusSeconds(1));

        assertThat(service.findAll()).isEmpty();
    }

    /** Reloj que se puede adelantar en los tests. */
    private static final class MutableClock extends Clock {
        private Instant now;

        MutableClock(Instant now) {
            this.now = now;
        }

        void advance(Duration duration) {
            now = now.plus(duration);
        }

        @Override
        public ZoneOffset getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(java.time.ZoneId zone) {
            return this;
        }

        @Override
        public Instant instant() {
            return now;
        }
    }
}
