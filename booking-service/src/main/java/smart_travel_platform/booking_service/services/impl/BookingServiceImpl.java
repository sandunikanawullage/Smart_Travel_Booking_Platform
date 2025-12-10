package smart_travel_platform.booking_service.services.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import smart_travel_platform.booking_service.clients.FlightClient;
import smart_travel_platform.booking_service.clients.HotelClient;
import smart_travel_platform.booking_service.dtos.requests.CreateBookingRequestDto;
import smart_travel_platform.booking_service.dtos.requests.CreateNotificationRequestDto;
import smart_travel_platform.booking_service.dtos.response.*;
import smart_travel_platform.booking_service.entities.BookingModel;
import smart_travel_platform.booking_service.enums.BookingStatus;
import smart_travel_platform.booking_service.exceptions.ApplicationException;
import smart_travel_platform.booking_service.repositories.BookingRepository;
import smart_travel_platform.booking_service.services.BookingService;


@Service
public class BookingServiceImpl implements BookingService {
    @Autowired
    private BookingRepository bookingRepository;
    @Autowired
    private WebClient userWebClient;
    @Autowired
    private WebClient notificationWebClient;
    @Autowired
    private FlightClient flightClient;
    @Autowired
    private HotelClient hotelClient;

    @Override
    public BasicResponseDto createBooking(CreateBookingRequestDto request) throws ApplicationException {
        try {
            UserDetailsResponseDto user = userWebClient.get()
                    .uri("/api/users/{id}", request.getUserId())
                    .retrieve()
                    .bodyToMono(UserDetailsResponseDto.class)
                    .block();
            if (user == null) {
                throw new ApplicationException(HttpStatus.NOT_FOUND, "User not found");
            }
            FlightDetailsResponseDto flight = flightClient.getFlightById(request.getFlightId());
            Boolean flightAvailable = flightClient.checkSeatAvailability(request.getFlightId());
            if (!flightAvailable) {
                throw new ApplicationException(HttpStatus.BAD_REQUEST, "Flight has no available seats");
            }
            HotelDetailsResponseDto hotel = hotelClient.getHotelById(request.getHotelId());
            Boolean hotelAvailable = hotelClient.checkRoomAvailability(request.getHotelId());
            if (!hotelAvailable) {
                throw new ApplicationException(HttpStatus.BAD_REQUEST, "Hotel has no available rooms");
            }
            Double totalCost = flight.getPrice() + hotel.getPricePerNight();
            BookingModel booking = BookingModel.builder()
                    .userId(request.getUserId())
                    .flightId(request.getFlightId())
                    .hotelId(request.getHotelId())
                    .travelDate(request.getTravelDate())
                    .status(BookingStatus.PENDING)
                    .totalCost(totalCost)
                    .build();
            bookingRepository.save(booking);
            CreateNotificationRequestDto notification = new CreateNotificationRequestDto(
                    "Booking " + booking.getId() + " confirmed",
                    request.getUserId()
            );
            notificationWebClient.post()
                    .uri("/api/notifications")
                    .bodyValue(notification)
                    .retrieve()
                    .bodyToMono(BasicResponseDto.class)
                    .block();
            return new BasicResponseDto("Booking created");

        } catch (ApplicationException e) {
            throw e;
        } catch (Exception e) {
            throw new ApplicationException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }
    }


    @Override
    public BasicResponseDto confirmBooking(Long bookingId) throws ApplicationException {
        try{
            BookingModel booking = bookingRepository.findById(bookingId)
                    .orElseThrow(() -> new ApplicationException(HttpStatus.NOT_FOUND,
                            "Booking not found"));
            FlightDetailsResponseDto flight = flightClient.getFlightById(booking.getFlightId());
            if (flight==null) {
                throw new ApplicationException(HttpStatus.BAD_REQUEST, "Flight has no available seats");
            }
            HotelDetailsResponseDto hotel = hotelClient.getHotelById(booking.getHotelId());
            if (hotel==null) {
                throw new ApplicationException(HttpStatus.BAD_REQUEST, "Hotel has no available rooms");
            }

            flightClient.updateReservedSeats(flight.getId(), 1);
            hotelClient.reserveHotelRooms(hotel.getId(), 1);
            booking.setStatus(BookingStatus.CONFIRMED);
            bookingRepository.save(booking);

        CreateNotificationRequestDto notification = new CreateNotificationRequestDto(
                "Booking confirmed",
                booking.getUserId()
        );

        notificationWebClient.post()
                .uri("/api/notifications")
                .bodyValue(notification)
                .retrieve()
                .bodyToMono(BasicResponseDto.class)
                .block();
            return new BasicResponseDto("Booking confirmed");
        } catch (Exception e) {
            throw new ApplicationException(HttpStatus.INTERNAL_SERVER_ERROR,  e.getMessage());
        }
    }

    @Override
    public BookingDetailsResponseDto getBookingDetailsById(Long bookingId) throws ApplicationException {
        try {
            BookingModel booking = bookingRepository.findById(bookingId)
                    .orElseThrow(() -> new ApplicationException(HttpStatus.NOT_FOUND, "Booking not found"));

            return BookingDetailsResponseDto.builder()
                    .id(booking.getId())
                    .userId(booking.getUserId())
                    .flightId(booking.getFlightId())
                    .hotelId(booking.getHotelId())
                    .travelDate(booking.getTravelDate())
                    .status(booking.getStatus())
                    .totalCost(booking.getTotalCost())
                    .build();
        } catch (ApplicationException e) {
            throw e;
        } catch (Exception e) {
            throw new ApplicationException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }
    }

    @Override
    public Page<BookingDetailsResponseDto> getAllBookings(int page, int size) throws ApplicationException {
        try {
            Pageable pageable = PageRequest.of(page, size);
            Page<BookingModel> bookings = bookingRepository.findAll(pageable);

            return bookings.map(b -> BookingDetailsResponseDto.builder()
                    .id(b.getId())
                    .userId(b.getUserId())
                    .flightId(b.getFlightId())
                    .hotelId(b.getHotelId())
                    .travelDate(b.getTravelDate())
                    .status(b.getStatus())
                    .totalCost(b.getTotalCost())
                    .build());
        } catch (Exception e) {
            throw new ApplicationException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }
    }
}
