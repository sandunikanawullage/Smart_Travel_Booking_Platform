package smart_travel_platform.hotel_service.services.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import smart_travel_platform.hotel_service.dtos.requests.CreateHotelRequestDto;
import smart_travel_platform.hotel_service.dtos.requests.UpdateHotelRequestDto;
import smart_travel_platform.hotel_service.dtos.responses.BasicResponseDto;
import smart_travel_platform.hotel_service.dtos.responses.HotelDetailsResponseDto;
import smart_travel_platform.hotel_service.entities.HotelModel;
import smart_travel_platform.hotel_service.exceptions.ApplicationException;
import smart_travel_platform.hotel_service.repositories.HotelRepository;
import smart_travel_platform.hotel_service.services.HotelService;

@Service
public class HotelServiceImpl implements HotelService {

    @Autowired
    private HotelRepository hotelRepository;

    @Override
    public BasicResponseDto createHotel(CreateHotelRequestDto request) throws ApplicationException {
        try {
            HotelModel hotel = HotelModel.builder()
                    .name(request.getName())
                    .location(request.getLocation())
                    .pricePerNight(request.getPricePerNight())
                    .roomsCount(request.getRoomsCount())
                    .roomsReservedCount(0)
                    .build();

            hotelRepository.save(hotel);
        } catch (Exception e) {
            throw new ApplicationException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }
        return new BasicResponseDto("Hotel created successfully");
    }

    @Override
    public Page<HotelDetailsResponseDto> getAllHotels(int page, int size, String sortBy, String direction) throws ApplicationException {
        Sort sort = Sort.by(direction.equalsIgnoreCase("asc") ? Sort.Direction.ASC : Sort.Direction.DESC, sortBy);
        Pageable pageable = PageRequest.of(page, size, sort);

        try {
            Page<HotelModel> hotels = hotelRepository.findAll(pageable);

            return hotels.map(hotel -> HotelDetailsResponseDto.builder()
                    .id(hotel.getId())
                    .name(hotel.getName())
                    .location(hotel.getLocation())
                    .pricePerNight(hotel.getPricePerNight())
                    .roomsCount(hotel.getRoomsCount())
                    .roomsReservedCount(hotel.getRoomsReservedCount())
                    .build());
        } catch (Exception e) {
            throw new ApplicationException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }
    }

    @Override
    public HotelDetailsResponseDto getHotelById(Long id) throws ApplicationException {
        try {
            HotelModel hotel = hotelRepository.findById(id)
                    .orElseThrow(() -> new ApplicationException(HttpStatus.NOT_FOUND, "Hotel not found"));

            return HotelDetailsResponseDto.builder()
                    .id(hotel.getId())
                    .name(hotel.getName())
                    .location(hotel.getLocation())
                    .pricePerNight(hotel.getPricePerNight())
                    .roomsCount(hotel.getRoomsCount())
                    .roomsReservedCount(hotel.getRoomsReservedCount())
                    .build();

        } catch (ApplicationException e) {
            throw e;
        } catch (Exception e) {
            throw new ApplicationException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }
    }

    @Override
    public BasicResponseDto updateHotelById(Long id, UpdateHotelRequestDto request) throws ApplicationException {
        HotelModel hotel = hotelRepository.findById(id)
                .orElseThrow(() -> new ApplicationException(HttpStatus.NOT_FOUND, "Hotel not found"));

        try {
            if (request.getName() != null) hotel.setName(request.getName());
            if (request.getLocation() != null) hotel.setLocation(request.getLocation());
            if (request.getPricePerNight() != null) hotel.setPricePerNight(request.getPricePerNight());
            if (request.getRoomsCount() != null) hotel.setRoomsCount(request.getRoomsCount());

            hotelRepository.save(hotel);
        } catch (Exception e) {
            throw new ApplicationException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }
        return new BasicResponseDto("Hotel updated successfully");
    }

    @Override
    public BasicResponseDto deleteHotel(Long id) throws ApplicationException {
        HotelModel hotel = hotelRepository.findById(id)
                .orElseThrow(() -> new ApplicationException(HttpStatus.NOT_FOUND, "Hotel not found"));

        try {
            hotelRepository.delete(hotel);
        } catch (Exception e) {
            throw new ApplicationException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }

        return new BasicResponseDto("Hotel deleted successfully");
    }

    @Override
    public BasicResponseDto reserveHotelRooms(Long id, int rooms) throws ApplicationException {
        HotelModel hotel = hotelRepository.findById(id)
                .orElseThrow(() -> new ApplicationException(HttpStatus.NOT_FOUND, "Hotel not found"));

        try {
            hotel.setRoomsReservedCount(hotel.getRoomsReservedCount() + rooms);
            hotelRepository.save(hotel);
        } catch (Exception e) {
            throw new ApplicationException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }

        return new BasicResponseDto("Rooms reserved successfully");
    }

    @Override
    public boolean isRoomsAvailable(Long hotelId) throws ApplicationException {
        HotelModel hotel = hotelRepository.findById(hotelId)
                .orElseThrow(() -> new ApplicationException(HttpStatus.NOT_FOUND, "Hotel not found"));
        return hotel.getRoomsReservedCount() < hotel.getRoomsCount();
    }
}
