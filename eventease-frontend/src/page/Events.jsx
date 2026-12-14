
import { useEffect, useState } from "react";
import { getActiveEvents } from "../services/eventService";

function Events() {

    const [events, setEvents] = useState([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState("");

    useEffect(() => {
        loadEvents();
    }, []);

    const loadEvents = async () => {
        try {
            setLoading(true);
            setError("");

            // Fetch only ACTIVE events from backend
            const data = await getActiveEvents();

            setEvents(data);

        } catch (err) {
            console.error("Event API Error:", err);
            setError("Unable to load events. Please try again.");

        } finally {
            setLoading(false);
        }
    };

    if (loading) {
        return (
            <div className="events-message">
                Loading events...
            </div>
        );
    }

    if (error) {
        return (
            <div className="events-message">
                {error}
            </div>
        );
    }

    return (
        <section className="events-section" id="events">

            <div className="section-top">
                <div>
                    <p className="section-label">
                        DISCOVER EXPERIENCES
                    </p>

                    <h2>
                        Upcoming <span>Events.</span>
                    </h2>

                    <p className="section-description">
                        Find your next unforgettable experience.
                    </p>
                </div>
            </div>

            {events.length === 0 ? (

                <div className="events-message">
                    No upcoming events available right now.
                </div>

            ) : (

                <div className="event-grid">

                    {events.map(event => (

                        <article className="event-card" key={event.id}>

                            <div className="event-art">

                                {event.bannerUrl ? (
                                    <img
                                        src={event.bannerUrl}
                                        alt={event.title}
                                    />
                                ) : (
                                    <span className="event-emoji">
                                        🎉
                                    </span>
                                )}

                                <span className="event-category">
                                    {event.city}
                                </span>

                            </div>

                            <div className="event-info">

                                <p className="event-date">
                                    {event.startsAt
                                        ? new Date(event.startsAt).toLocaleString(
                                            "en-IN",
                                            {
                                                day: "2-digit",
                                                month: "short",
                                                year: "numeric",
                                                hour: "2-digit",
                                                minute: "2-digit"
                                            }
                                        )
                                        : "Date not available"}
                                </p>

                                <h3>{event.title}</h3>

                                <p className="event-location">
                                    📍 {event.venueName}, {event.city}
                                </p>

                                <div className="event-bottom">

                                    <div>
                                        <small>Starting from</small>
                                        <strong>₹{event.ticketPrice}</strong>
                                    </div>

                                    {event.status === "ACTIVE" &&
                                    event.availableSeats > 0 ? (

                                        <button className="book-button">
                                            Book Now ↗
                                        </button>

                                    ) : (

                                        <button
                                            className="book-button"
                                            disabled
                                        >
                                            {event.status === "CANCELLED"
                                                ? "Event Cancelled"
                                                : event.status === "COMPLETED"
                                                    ? "Event Ended"
                                                    : event.availableSeats <= 0
                                                        ? "Sold Out"
                                                        : "Not Available"}
                                        </button>

                                    )}

                                </div>

                            </div>

                        </article>

                    ))}

                </div>

            )}

        </section>
    );
}

export default Events;
