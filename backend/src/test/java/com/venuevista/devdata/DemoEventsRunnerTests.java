package com.venuevista.devdata;

import com.venuevista.event.Event;
import com.venuevista.event.EventRepository;
import com.venuevista.event.EventSeatRepository;
import com.venuevista.event.EventStatus;
import com.venuevista.venue.Venue;
import com.venuevista.venue.VenueRepository;
import org.junit.jupiter.api.Test;
import org.springframework.boot.ApplicationArguments;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class DemoEventsRunnerTests {

	private final VenueRepository venues = mock(VenueRepository.class);
	private final EventRepository events = mock(EventRepository.class);
	private final EventSeatRepository eventSeats = mock(EventSeatRepository.class);
	private final Clock clock = Clock.fixed(Instant.parse("2026-12-09T09:00:00Z"), ZoneOffset.UTC);

	@Test
	void seedsThreeClearlyMarkedOnSaleEventsWithSeats() {
		given(venues.findByName(anyString())).willReturn(Optional.empty());
		given(events.existsByTitle(anyString())).willReturn(false);
		when(venues.save(any(Venue.class))).thenAnswer(invocation -> invocation.getArgument(0));
		when(events.save(any(Event.class))).thenAnswer(invocation -> invocation.getArgument(0));

		new DemoEventsRunner(venues, events, eventSeats, clock).run(mock(ApplicationArguments.class));

		var savedEvents = org.mockito.ArgumentCaptor.forClass(Event.class);
		verify(events, times(3)).save(savedEvents.capture());
		assertThat(savedEvents.getAllValues())
				.extracting(Event::getTitle)
				.allMatch(title -> title.startsWith("[DEMO]"));
		assertThat(savedEvents.getAllValues())
				.allSatisfy(event -> {
					assertThat(event.getStatus()).isEqualTo(EventStatus.ON_SALE);
					assertThat(event.getStartsAt()).isAfter(clock.instant());
				});
		verify(eventSeats, times(3)).saveAll(any(Iterable.class));
	}
}
