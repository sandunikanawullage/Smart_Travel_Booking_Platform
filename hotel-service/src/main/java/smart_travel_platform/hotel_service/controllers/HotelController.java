package smart_travel_platform.hotel_service.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import smart_travel_platform.hotel_service.dtos.requests.CreateHotelRequestDto;
import smart_travel_platform.hotel_service.dtos.requests.UpdateHotelRequestDto;
import smart_travel_platform.hotel_service.dtos.responses.BasicResponseDto;
import smart_travel_platform.hotel_service.dtos.responses.HotelDetailsResponseDto;
import smart_travel_platform.hotel_service.exceptions.ApplicationException;
import smart_travel_platform.hotel_service.services.HotelService;

@RestController
@RequestMapping("/api/hotels")
public class HotelController {
    @Autowired
    private HotelService hotelService;

    @PostMapping
    public ResponseEntity<BasicResponseDto> createHotel(@Valid @RequestBody CreateHotelRequestDto request) throws ApplicationException {
        BasicResponseDto response = hotelService.createHotel(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<Page<HotelDetailsResponseDto>> getAllHotels(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String direction
    ) throws ApplicationException {
        Page<HotelDetailsResponseDto> hotels = hotelService.getAllHotels(page, size, sortBy, direction);
        return ResponseEntity.status(HttpStatus.OK).body(hotels);
    }

    @GetMapping("/{id}")
    public ResponseEntity<HotelDetailsResponseDto> getHotelById(@PathVariable Long id) throws ApplicationException {
        HotelDetailsResponseDto hotel = hotelService.getHotelById(id);
        return ResponseEntity.status(HttpStatus.OK).body(hotel);
    }

    @PutMapping("/{id}")
    public ResponseEntity<BasicResponseDto> updateHotelById(
            @PathVariable Long id,
            @Valid @RequestBody UpdateHotelRequestDto request
    ) throws ApplicationException {
        BasicResponseDto response = hotelService.updateHotelById(id, request);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<BasicResponseDto> deleteHotel(@PathVariable Long id) throws ApplicationException {
        BasicResponseDto response = hotelService.deleteHotel(id);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @PutMapping("/reserve/{id}")
    public ResponseEntity<BasicResponseDto> reserveHotelRooms(
            @PathVariable Long id,
            @RequestParam int rooms
    ) throws ApplicationException {
        BasicResponseDto response = hotelService.reserveHotelRooms(id, rooms);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @GetMapping("/availability/{id}")
    public ResponseEntity<Boolean> checkRoomAvailability(@PathVariable Long id) throws ApplicationException {
        boolean available = hotelService.isRoomsAvailable(id);
        return ResponseEntity.status(HttpStatus.OK).body(available);
    }
}
