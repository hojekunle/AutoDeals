package com.autodeals.infrastructure.seed;

import com.autodeals.application.port.AuctionRepository;
import com.autodeals.application.port.MakeRepository;
import com.autodeals.application.port.PlatformFeeConfigRepository;
import com.autodeals.application.port.UserRepository;
import com.autodeals.application.port.VehicleListingRepository;
import com.autodeals.domain.entity.Auction;
import com.autodeals.domain.entity.Make;
import com.autodeals.domain.entity.Model;
import com.autodeals.domain.entity.PlatformFeeConfig;
import com.autodeals.domain.entity.User;
import com.autodeals.domain.entity.VehicleListing;
import com.autodeals.domain.enums.BodyType;
import com.autodeals.domain.enums.FuelType;
import com.autodeals.domain.enums.Role;
import com.autodeals.domain.enums.TransmissionType;
import com.autodeals.infrastructure.auction.AuctionCache;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final UserRepository userRepository;
    private final MakeRepository makeRepository;
    private final VehicleListingRepository listingRepository;
    private final AuctionRepository auctionRepository;
    private final PlatformFeeConfigRepository feeConfigRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuctionCache auctionCache;

    public DataSeeder(UserRepository userRepository,
                      MakeRepository makeRepository,
                      VehicleListingRepository listingRepository,
                      AuctionRepository auctionRepository,
                      PlatformFeeConfigRepository feeConfigRepository,
                      PasswordEncoder passwordEncoder,
                      AuctionCache auctionCache) {
        this.userRepository = userRepository;
        this.makeRepository = makeRepository;
        this.listingRepository = listingRepository;
        this.auctionRepository = auctionRepository;
        this.feeConfigRepository = feeConfigRepository;
        this.passwordEncoder = passwordEncoder;
        this.auctionCache = auctionCache;
    }

    @Override
    @Transactional
    public void run(String... args) {
        try {
            seed();
        } catch (Exception e) {
            log.error("Seed data failed — API will continue without demo data", e);
        }
    }

    private void seed() {
        if (userRepository.findByEmail("admin@autodeals.com").isPresent()) {
            log.info("Seed data already present — skipping");
            return;
        }
        log.info("Seeding AutoDeals sample data...");

        User admin = userRepository.save(new User(
                "admin@autodeals.com",
                passwordEncoder.encode("Admin123!"),
                "Platform",
                "Admin",
                Set.of(Role.ADMIN)
        ));

        User dealer = userRepository.save(new User(
                "dealer@autodeals.com",
                passwordEncoder.encode("Dealer123!"),
                "Premier",
                "Motors",
                Set.of(Role.DEALER)
        ));
        dealer.setCompanyName("Premier Motors Ltd");
        userRepository.save(dealer);

        User buyer = userRepository.save(new User(
                "buyer@autodeals.com",
                passwordEncoder.encode("Buyer123!"),
                "Sam",
                "Buyer",
                Set.of(Role.BUYER)
        ));

        User reviewer = userRepository.save(new User(
                "reviewer@autodeals.com",
                passwordEncoder.encode("Reviewer123!"),
                "Riley",
                "Reviewer",
                Set.of(Role.REVIEWER)
        ));

        feeConfigRepository.save(new PlatformFeeConfig(new BigDecimal("2.50"),
                new BigDecimal("25.00"), new BigDecimal("2500.00")));

        Map<String, List<String>> catalog = Map.of(
                "BMW", List.of("3 Series", "5 Series", "X5", "M4"),
                "Audi", List.of("A3", "A4", "Q5", "RS6"),
                "Mercedes", List.of("C-Class", "E-Class", "GLC", "A-Class"),
                "Ford", List.of("Focus", "Fiesta", "Puma", "Mustang"),
                "Toyota", List.of("Corolla", "Yaris", "RAV4", "Supra"),
                "Volkswagen", List.of("Golf", "Polo", "Tiguan", "Passat")
        );

        Make bmw = null;
        Model bmw3 = null;
        for (var entry : catalog.entrySet()) {
            Make make = new Make(entry.getKey());
            for (String modelName : entry.getValue()) {
                make.addModel(new Model(modelName, make));
            }
            Make saved = makeRepository.save(make);
            if ("BMW".equals(entry.getKey())) {
                bmw = saved;
                bmw3 = saved.getModels().stream()
                        .filter(m -> "3 Series".equals(m.getName()))
                        .findFirst()
                        .orElse(saved.getModels().getFirst());
            }
        }

        String[] images = {
                "https://images.unsplash.com/photo-1555215695-3004980ad54e?auto=format&fit=crop&w=1200&q=80",
                "https://images.unsplash.com/photo-1617531653332-bd46c24f2068?auto=format&fit=crop&w=1200&q=80",
                "https://images.unsplash.com/photo-1606664515524-ed2f786a0bd6?auto=format&fit=crop&w=1200&q=80",
                "https://images.unsplash.com/photo-1494976388531-d1058494cdd8?auto=format&fit=crop&w=1200&q=80",
                "https://images.unsplash.com/photo-1503376780353-7e6692767b70?auto=format&fit=crop&w=1200&q=80",
                "https://images.unsplash.com/photo-1542362567-b07e54358753?auto=format&fit=crop&w=1200&q=80",
                "https://images.unsplash.com/photo-1552519507-da3b142c6e3d?auto=format&fit=crop&w=1200&q=80",
                "https://images.unsplash.com/photo-1583121274602-3e282f39ba1f?auto=format&fit=crop&w=1200&q=80"
        };

        VehicleListing listing1 = new VehicleListing(
                dealer, bmw, bmw3,
                "2021 BMW 320d M Sport — Low Mileage",
                "Immaculate BMW 3 Series with full service history, adaptive cruise, and premium package.",
                2021, 18500, new BigDecimal("28995"), "GBP",
                FuelType.DIESEL, TransmissionType.AUTOMATIC, BodyType.SALOON
        );
        listing1.setDoors(4);
        listing1.setSeats(5);
        listing1.setColour("Black Sapphire");
        listing1.setEngineSize(new BigDecimal("2.0"));
        listing1.updateLocation(51.5074, -0.1278, "SW1A 1AA", "London", "Greater London");
        listing1.addImageUrl(images[0]);
        listing1.addImageUrl(images[1]);
        listing1.addImageUrl(images[5]);
        listing1.addImageUrl(images[6]);
        listing1.setFeatured(true);
        listing1.publish();
        listing1 = listingRepository.save(listing1);

        Make audi = makeRepository.findByName("Audi").orElseThrow();
        Model audiA4 = audi.getModels().stream().filter(m -> "A4".equals(m.getName())).findFirst().orElseThrow();
        VehicleListing listing2 = new VehicleListing(
                dealer, audi, audiA4,
                "2020 Audi A4 S Line Quattro",
                "One owner Audi A4 with Quattro AWD, virtual cockpit, and Bang & Olufsen sound.",
                2020, 32000, new BigDecimal("24950"), "GBP",
                FuelType.PETROL, TransmissionType.AUTOMATIC, BodyType.SALOON
        );
        listing2.setColour("Glacier White");
        listing2.setDoors(4);
        listing2.setSeats(5);
        listing2.setPreviousOwners(1);
        listing2.updateLocation(53.4808, -2.2426, "M1 1AE", "Manchester", "Greater Manchester");
        listing2.addImageUrl(images[2]);
        listing2.addImageUrl(images[5]);
        listing2.addImageUrl(images[6]);
        listing2.addImageUrl(images[0]);
        listing2.setFeatured(true);
        listing2.publish();
        listing2 = listingRepository.save(listing2);

        Make toyota = makeRepository.findByName("Toyota").orElseThrow();
        Model rav4 = toyota.getModels().stream().filter(m -> "RAV4".equals(m.getName())).findFirst().orElseThrow();
        VehicleListing pendingListing = new VehicleListing(
                dealer, toyota, rav4,
                "2022 Toyota RAV4 Hybrid — Pending auction review",
                "Low-mileage hybrid SUV submitted for auction. Awaiting reviewer approval of the go-live window.",
                2022, 14500, new BigDecimal("27995"), "GBP",
                FuelType.HYBRID, TransmissionType.AUTOMATIC, BodyType.SUV
        );
        pendingListing.setColour("Silver Sky");
        pendingListing.setDoors(5);
        pendingListing.setSeats(5);
        pendingListing.setPreviousOwners(1);
        pendingListing.updateLocation(51.4545, -2.5879, "BS1 4DJ", "Bristol", "South West");
        pendingListing.addImageUrl(images[1]);
        pendingListing.addImageUrl(images[7]);
        pendingListing.addImageUrl(images[2]);
        pendingListing.setFeatured(true);
        pendingListing.publish();
        pendingListing = listingRepository.save(pendingListing);

        Make ford = makeRepository.findByName("Ford").orElseThrow();
        Model mustang = ford.getModels().stream().filter(m -> "Mustang".equals(m.getName())).findFirst().orElseThrow();
        VehicleListing auctionListing = new VehicleListing(
                dealer, ford, mustang,
                "2019 Ford Mustang GT 5.0 — Auction",
                "Iconic Mustang GT with performance pack. Live auction — don't miss out!",
                2019, 28000, new BigDecimal("32995"), "GBP",
                FuelType.PETROL, TransmissionType.MANUAL, BodyType.COUPE
        );
        auctionListing.setColour("Race Red");
        auctionListing.setDoors(2);
        auctionListing.setSeats(4);
        auctionListing.setPreviousOwners(2);
        auctionListing.updateLocation(52.4862, -1.8904, "B1 1BB", "Birmingham", "West Midlands");
        auctionListing.addImageUrl(images[3]);
        auctionListing.addImageUrl(images[4]);
        auctionListing.addImageUrl(images[1]);
        auctionListing.addImageUrl(images[7]);
        auctionListing.setFeatured(true);
        auctionListing.publish();
        auctionListing = listingRepository.save(auctionListing);

        Make mercedes = makeRepository.findByName("Mercedes").orElse(null);
        if (mercedes != null) {
            var glc = mercedes.getModels().stream().filter(m -> "GLC".equals(m.getName())).findFirst();
            if (glc.isPresent()) {
                VehicleListing truckListing = new VehicleListing(
                        dealer, mercedes, glc.get(),
                        "2021 Mercedes-Benz X-Class style pickup pack",
                        "Commercial-ready pickup alternative listed for sale — truck category reporting sample.",
                        2021, 41000, new BigDecimal("27995"), "GBP",
                        FuelType.DIESEL, TransmissionType.AUTOMATIC, BodyType.PICKUP
                );
                truckListing.setColour("Obsidian Black");
                truckListing.setDoors(4);
                truckListing.setSeats(5);
                truckListing.setPreviousOwners(1);
                truckListing.updateLocation(53.4084, -2.9916, "L1 8JQ", "Liverpool", "North West");
                truckListing.addImageUrl(images[5]);
                truckListing.addImageUrl(images[6]);
                truckListing.addImageUrl(images[1]);
                truckListing.publish();
                listingRepository.save(truckListing);
            }
        }

        Model puma = ford.getModels().stream().filter(m -> "Puma".equals(m.getName())).findFirst().orElse(null);
        if (puma != null) {
            // Use OTHER body as motorcycle stand-in if needed — prefer MOTORCYCLE enum
            VehicleListing bikeListing = new VehicleListing(
                    dealer, ford, puma,
                    "2022 Adventure motorcycle — demo inventory",
                    "Two-wheeler sample for motorcycle reporting filters and inventory charts.",
                    2022, 6200, new BigDecimal("8995"), "GBP",
                    FuelType.PETROL, TransmissionType.MANUAL, BodyType.MOTORCYCLE
            );
            bikeListing.setColour("Graphite");
            bikeListing.setPreviousOwners(1);
            bikeListing.updateLocation(51.4545, -2.5879, "BS1 4DJ", "Bristol", "South West");
            bikeListing.addImageUrl(images[7]);
            bikeListing.addImageUrl(images[4]);
            bikeListing.addImageUrl(images[0]);
            bikeListing.publish();
            listingRepository.save(bikeListing);
        }

        Instant start = Instant.now().minus(1, ChronoUnit.HOURS);
        Instant end = Instant.now().plus(3, ChronoUnit.DAYS);
        Auction liveAuction = new Auction(
                auctionListing, dealer,
                new BigDecimal("25000.00"),
                new BigDecimal("30000.00"),
                new BigDecimal("250.00"),
                start, end
        );
        liveAuction.forceLiveForSeed();
        liveAuction = auctionRepository.save(liveAuction);
        auctionCache.putHighestBid(liveAuction.getId(), liveAuction.getStartingBid(), null, 0, end);

        Instant upcomingStart = Instant.now().plus(2, ChronoUnit.DAYS);
        Instant upcomingEnd = upcomingStart.plus(2, ChronoUnit.DAYS);
        Auction upcoming = new Auction(
                listing2, dealer,
                new BigDecimal("18000.00"),
                new BigDecimal("22000.00"),
                new BigDecimal("150.00"),
                upcomingStart, upcomingEnd
        );
        upcoming.approve(reviewer, upcomingStart, upcomingEnd, "Approved — strong listing photos and reserve looks fair.");
        upcoming = auctionRepository.save(upcoming);
        auctionCache.putHighestBid(upcoming.getId(), upcoming.getStartingBid(), null, 0, upcomingEnd);

        Instant pendingStart = Instant.now().plus(5, ChronoUnit.DAYS);
        Instant pendingEnd = pendingStart.plus(3, ChronoUnit.DAYS);
        Auction pending = new Auction(
                pendingListing, dealer,
                new BigDecimal("20000.00"),
                new BigDecimal("24000.00"),
                new BigDecimal("200.00"),
                pendingStart, pendingEnd
        );
        pending = auctionRepository.save(pending);

        Make vw = makeRepository.findByName("Volkswagen").orElse(null);
        if (vw != null) {
            Model golf = vw.getModels().stream().filter(m -> "Golf".equals(m.getName())).findFirst().orElse(null);
            if (golf != null) {
                VehicleListing completedListing = new VehicleListing(
                        dealer, vw, golf,
                        "2018 Volkswagen Golf GTI — Completed auction",
                        "Previous auction ended without settlement. Admin can requeue to upcoming.",
                        2018, 54000, new BigDecimal("14995"), "GBP",
                        FuelType.PETROL, TransmissionType.MANUAL, BodyType.HATCHBACK
                );
                completedListing.setColour("Tornado Red");
                completedListing.updateLocation(53.8008, -1.5491, "LS1 1BA", "Leeds", "Yorkshire");
                completedListing.addImageUrl(images[0]);
                completedListing.publish();
                completedListing = listingRepository.save(completedListing);

                Instant completedStart = Instant.now().minus(10, ChronoUnit.DAYS);
                Instant completedEnd = Instant.now().minus(7, ChronoUnit.DAYS);
                Auction completed = new Auction(
                        completedListing, dealer,
                        new BigDecimal("12000.00"),
                        new BigDecimal("14000.00"),
                        new BigDecimal("100.00"),
                        completedStart, completedEnd
                );
                completed.forceLiveForSeed();
                completed.end();
                auctionRepository.save(completed);
                log.info("Seeded completed auction {}", completed.getId());
            }
        }

        log.info("Seeded admin={}, dealer={}, buyer={}, reviewer={}, live={}, upcoming={}, pending={}",
                admin.getEmail(), dealer.getEmail(), buyer.getEmail(), reviewer.getEmail(),
                liveAuction.getId(), upcoming.getId(), pending.getId());
    }
}
