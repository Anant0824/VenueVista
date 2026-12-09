package com.venuevista.support;

import com.venuevista.event.Event;
import com.venuevista.event.EventRepository;
import com.venuevista.event.EventSeat;
import com.venuevista.event.EventSeatRepository;
import com.venuevista.venue.Seat;
import com.venuevista.venue.SeatSection;
import com.venuevista.venue.Venue;
import com.venuevista.venue.VenueRepository;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Builds a small on-sale event for tests to work against.
 */
@Component
public class VenueVistaFixtures {

	private final VenueRepository venues;
	private final EventRepository events;
	private final EventSeatRepository eventSeats;
	private final JdbcTemplate jdbc;
	private final StringRedisTemplate redis;

	public VenueVistaFixtures(VenueRepository venues, EventRepository events,
			EventSeatRepository eventSeats, JdbcTemplate jdbc, StringRedisTemplate redis) {
		this.venues = venues;
		this.events = events;
		this.eventSeats = eventSeats;
		this.jdbc = jdbc;
		this.redis = redis;
	}

	/** A three-seat hall with one event on sale, priced at Rs 1,200 a seat. */
	public Event onSaleEvent() {
		return onSaleEvent(Instant.now());
	}

	/** Creates an on-sale event relative to the supplied test clock instant. */
	public Event onSaleEvent(Instant now) {
		Venue venue = new Venue("Test Hall " + UUID.randomUUID(), "Mumbai");
		SeatSection stalls = venue.addSection("Stalls", 1);
		stalls.addSeat("A", 1);
		stalls.addSeat("A", 2);
		stalls.addSeat("A", 3);
		venues.save(venue);

		Event event = new Event(venue, "Test Performance",
				now.plus(Duration.ofDays(7)),
				now.minus(Duration.ofHours(1)),
				now.plus(Duration.ofDays(6)));
		event.openSales();
		events.save(event);

		for (Seat seat : venue.getSections().get(0).getSeats()) {
			eventSeats.save(new EventSeat(event, seat, 120_000L));
		}
		return event;
	}

	/** A hall with at least {@code seatCount} seats, all on sale at Rs 1,200. */
	public Event largeVenueEvent(int seatCount) {
		Venue venue = new Venue("Load Test Arena " + UUID.randomUUID(), "Mumbai");
		SeatSection stalls = venue.addSection("Stalls", 1);

		int perRow = 20;
		int rows = (seatCount + perRow - 1) / perRow;
		for (int row = 0; row < rows; row++) {
			String label = String.format("%02d", row + 1);
			for (int number = 1; number <= perRow; number++) {
				stalls.addSeat(label, number);
			}
		}
		venues.save(venue);

		Instant now = Instant.now();
		Event event = new Event(venue, "Load Test Performance",
				now.plus(Duration.ofDays(7)),
				now.minus(Duration.ofHours(1)),
				now.plus(Duration.ofDays(6)));
		event.openSales();
		events.save(event);

		List<EventSeat> priced = new ArrayList<>();
		for (Seat seat : venue.getSections().get(0).getSeats()) {
			priced.add(new EventSeat(event, seat, 120_000L));
		}
		eventSeats.saveAll(priced);

		return event;
	}

	public List<EventSeat> seatsOf(Event event) {
		return eventSeats.findSeatMap(event.getId());
	}

	/** Disables an account without going through any service. */
	public void disableAccount(Long userId) {
		jdbc.update("update app_user set enabled = false where id = ?", userId);
	}

	/**
	 * Wipes every domain table, and the Redis guard keys with them.
	 * <p>
	 * Needed by tests that cannot roll back, a concurrency test has to commit
	 * its transactions for the race to exist at all.
	 * <p>
	 * Redis has to be cleared too. {@code restart identity} hands the next test
	 * the same seat ids, and a guard key left over from the previous one would
	 * turn its first caller away for a seat that no longer exists.
	 */
	public void wipe() {
		jdbc.execute("""
				truncate table booking_seat, booking, event_seat, seat, seat_section, event, venue,
				               refresh_token, app_user, payment, idempotency_key, webhook_event,
				               outbox_message
				restart identity cascade
				""");

		Set<String> guardKeys = redis.keys("Venue Vista:hold:*");
		if (guardKeys != null && !guardKeys.isEmpty()) {
			redis.delete(guardKeys);
		}
	}

}
