package com.example.aviation.config;

import com.example.aviation.entity.AppUser;
import com.example.aviation.entity.Location;
import com.example.aviation.entity.Transportation;
import com.example.aviation.enums.Role;
import com.example.aviation.enums.TransportationType;
import com.example.aviation.repository.AppUserRepository;
import com.example.aviation.repository.LocationRepository;
import com.example.aviation.repository.TransportationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final AppUserRepository appUserRepository;
    private final LocationRepository locationRepository;
    private final TransportationRepository transportationRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {

        seedUsers();

        if (locationRepository.count() > 0) {
            return;
        }

        // LOCATIONS

        Location ccist = saveLocation("Istanbul City Center", "Turkey", "Istanbul", "CCIST");
        Location ist = saveLocation("Istanbul Airport", "Turkey", "Istanbul", "IST");
        Location saw = saveLocation("Sabiha Gokcen Airport", "Turkey", "Istanbul", "SAW");

        Location lhr = saveLocation("London Heathrow Airport", "UK", "London", "LHR");
        Location wembley = saveLocation("Wembley Stadium", "UK", "London", "WEMB");

        Location ccank = saveLocation("Ankara City Center", "Turkey", "Ankara", "CCANK");
        Location esb = saveLocation("Ankara Airport", "Turkey", "Ankara", "ESB");

        // ------------------------------------------------
        // ISTANBUL  -> AIRPORTS
        // ------------------------------------------------

        saveTransportation(ccist, ist, TransportationType.BUS);
        saveTransportation(ccist, ist, TransportationType.UBER);

        saveTransportation(ccist, saw, TransportationType.BUS);
        saveTransportation(ccist, saw, TransportationType.UBER);

        // RETURN

        saveTransportation(ist, ccist, TransportationType.BUS);
        saveTransportation(ist, ccist, TransportationType.UBER);

        saveTransportation(saw, ccist, TransportationType.BUS);
        saveTransportation(saw, ccist, TransportationType.UBER);

        // ------------------------------------------------
        // FLIGHTS ISTANBUL -> LONDON
        // ------------------------------------------------

        saveTransportation(ist, lhr, TransportationType.FLIGHT);
        saveTransportation(saw, lhr, TransportationType.FLIGHT);

        // RETURN

        saveTransportation(lhr, ist, TransportationType.FLIGHT);
        saveTransportation(lhr, saw, TransportationType.FLIGHT);

        // ------------------------------------------------
        // LONDON AIRPORT -> CITY
        // ------------------------------------------------

        saveTransportation(lhr, wembley, TransportationType.BUS);
        saveTransportation(lhr, wembley, TransportationType.UBER);

        // RETURN

        saveTransportation(wembley, lhr, TransportationType.BUS);
        saveTransportation(wembley, lhr, TransportationType.UBER);

        // ------------------------------------------------
        // ANKARA  -> AIRPORT
        // ------------------------------------------------

        saveTransportation(ccank, esb, TransportationType.BUS);
        saveTransportation(ccank, esb, TransportationType.UBER);

        // RETURN

        saveTransportation(esb, ccank, TransportationType.BUS);
        saveTransportation(esb, ccank, TransportationType.UBER);

        // ------------------------------------------------
        // ANKARA -> ISTANBUL
        // ------------------------------------------------

        saveTransportation(esb, ist, TransportationType.FLIGHT);
        saveTransportation(ist, esb, TransportationType.FLIGHT);
    }

    private void seedUsers() {

        if (appUserRepository.count() > 0) {
            return;
        }

        appUserRepository.save(AppUser.builder()
                .username("admin")
                .password(passwordEncoder.encode("admin123"))
                .role(Role.ROLE_ADMIN)
                .build());

        appUserRepository.save(AppUser.builder()
                .username("agency")
                .password(passwordEncoder.encode("agency123"))
                .role(Role.ROLE_AGENCY)
                .build());
    }

    private Location saveLocation(String name, String country, String city, String code) {
        return locationRepository.save(
                Location.builder()
                        .name(name)
                        .country(country)
                        .city(city)
                        .locationCode(code)
                        .build()
        );
    }

    private void saveTransportation(Location origin,
                                    Location destination,
                                    TransportationType type) {

        transportationRepository.save(
                Transportation.builder()
                        .originLocation(origin)
                        .destinationLocation(destination)
                        .transportationType(type)
                        .operatingDays(Set.of(1,2,3,4,5,6,7))
                        .build()
        );
    }
}
