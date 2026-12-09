package com.venuevista.devdata;

import com.venuevista.event.Event;
import com.venuevista.event.EventRepository;
import com.venuevista.event.EventSeat;
import com.venuevista.event.EventSeatRepository;
import com.venuevista.venue.Seat;
import com.venuevista.venue.SeatSection;
import com.venuevista.venue.Venue;
import com.venuevista.venue.VenueRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

@Component
@Profile("demo-events")
public class DemoEventsRunner implements ApplicationRunner {

	private static final ZoneId HOUSE_TIME = ZoneId.of("Asia/Kolkata");
	private static final List<DemoEvent> DEMO_EVENTS = List.of(
			new DemoEvent("[DEMO] Hindustani Classical Night", "Demo Prithvi Playhouse", "Mumbai", 14),
			new DemoEvent("[DEMO] Stand-up After Dark", "Demo Comedy Room", "Bengaluru", 21),
			new DemoEvent("[DEMO] Indie Music Showcase", "Demo Open Air Stage", "Delhi", 28));

	private final VenueRepository venues;
	private final EventRepository events;
	private final EventSeatRepository eventSeats;
	private final Clock clock;

	public DemoEventsRunner(VenueRepository venues, EventRepository events,
			EventSeatRepository eventSeats, Clock clock) {
		this.venues = venues;
		this.events = events;
		this.eventSeats = eventSeats;
		this.clock = clock;
	}

	@Override
	@Transactional
	public void run(ApplicationArguments args) {
		Instant now = clock.instant();
		for (DemoEvent demo : DEMO_EVENTS) {
			if (events.existsByTitle(demo.title())) {
				continue;
			}

			Venue venue = venues.findByName(demo.venueName())
					.orElseGet(() -> venues.save(buildVenue(demo)));

			Instant startsAt = LocalDate.now(clock.withZone(HOUSE_TIME))
					.plusDays(demo.daysFromNow())
					.atTime(19, 30)
					.atZone(HOUSE_TIME)
					.toInstant();
			Event event = new Event(
					venue,
					demo.title(),
					startsAt,
					now.minus(Duration.ofMinutes(1)),
					startsAt.minus(Duration.ofHours(1)));
			event.openSales();
			events.save(event);
			eventSeats.saveAll(priceSeats(event, venue));
		}
	}

	private Venue buildVenue(DemoEvent demo) {
		Venue venue = new Venue(demo.venueName(), demo.city());
		SeatSection stalls = venue.addSection("Stalls", 1);
		addRows(stalls, List.of("A", "B"), 8);

		SeatSection balcony = venue.addSection("Balcony", 2);
		addRows(balcony, List.of("C", "D"), 8);
		return venue;
	}

	private void addRows(SeatSection section, List<String> rows, int seatsPerRow) {
		for (String row : rows) {
			for (int number = 1; number <= seatsPerRow; number++) {
				section.addSeat(row, number);
			}
		}
	}

	private List<EventSeat> priceSeats(Event event, Venue venue) {
		List<EventSeat> priced = new ArrayList<>();
		for (SeatSection section : venue.getSections()) {
			long priceMinor = section.getName().equals("Stalls") ? 100_000L : 60_000L;
			for (Seat seat : section.getSeats()) {
				priced.add(new EventSeat(event, seat, priceMinor));
			}
		}
		return priced;
	}

	private record DemoEvent(String title, String venueName, String city, int daysFromNow) {
	}
}
