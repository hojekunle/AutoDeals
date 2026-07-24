package com.autodeals.infrastructure.admin;

import com.autodeals.application.dto.VehicleListingDto;
import com.autodeals.application.exception.NotFoundException;
import com.autodeals.application.port.DisputeRepository;
import com.autodeals.application.port.PlatformFeeConfigRepository;
import com.autodeals.application.port.ReportRepository;
import com.autodeals.application.port.UserRepository;
import com.autodeals.application.port.VehicleListingRepository;
import com.autodeals.application.service.AdminService;
import com.autodeals.domain.entity.Dispute;
import com.autodeals.domain.entity.PlatformFeeConfig;
import com.autodeals.domain.entity.Report;
import com.autodeals.domain.entity.User;
import com.autodeals.domain.entity.VehicleListing;
import com.autodeals.domain.enums.DisputeStatus;
import com.autodeals.domain.enums.ListingStatus;
import com.autodeals.infrastructure.mapper.DtoMapper;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AdminServiceImpl implements AdminService {

    private final UserRepository userRepository;
    private final VehicleListingRepository listingRepository;
    private final ReportRepository reportRepository;
    private final DisputeRepository disputeRepository;
    private final PlatformFeeConfigRepository feeConfigRepository;
    private final DtoMapper mapper;

    public AdminServiceImpl(UserRepository userRepository,
                            VehicleListingRepository listingRepository,
                            ReportRepository reportRepository,
                            DisputeRepository disputeRepository,
                            PlatformFeeConfigRepository feeConfigRepository,
                            DtoMapper mapper) {
        this.userRepository = userRepository;
        this.listingRepository = listingRepository;
        this.reportRepository = reportRepository;
        this.disputeRepository = disputeRepository;
        this.feeConfigRepository = feeConfigRepository;
        this.mapper = mapper;
    }

    @Override
    @Transactional
    public void banUser(UUID userId, String reason, UUID adminId) {
        requireAdmin(adminId);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User", userId));
        user.ban(reason);
        userRepository.save(user);
    }

    @Override
    @Transactional
    public void unbanUser(UUID userId, UUID adminId) {
        requireAdmin(adminId);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User", userId));
        user.unban();
        userRepository.save(user);
    }

    @Override
    @Transactional
    public VehicleListingDto flagListing(UUID listingId, UUID adminId) {
        requireAdmin(adminId);
        VehicleListing listing = listingRepository.findById(listingId)
                .orElseThrow(() -> new NotFoundException("VehicleListing", listingId));
        listing.flag();
        return mapper.toDto(listingRepository.save(listing));
    }

    @Override
    @Transactional
    public VehicleListingDto removeListing(UUID listingId, UUID adminId) {
        requireAdmin(adminId);
        VehicleListing listing = listingRepository.findById(listingId)
                .orElseThrow(() -> new NotFoundException("VehicleListing", listingId));
        listing.remove();
        return mapper.toDto(listingRepository.save(listing));
    }

    @Override
    @Transactional
    public void resolveReport(UUID reportId, UUID adminId) {
        User admin = requireAdmin(adminId);
        Report report = reportRepository.findById(reportId)
                .orElseThrow(() -> new NotFoundException("Report", reportId));
        report.resolve(admin);
        reportRepository.save(report);
    }

    @Override
    @Transactional
    public void resolveDispute(UUID disputeId, DisputeStatus resolution, String notes, UUID adminId) {
        requireAdmin(adminId);
        Dispute dispute = disputeRepository.findById(disputeId)
                .orElseThrow(() -> new NotFoundException("Dispute", disputeId));
        if (dispute.getStatus() == DisputeStatus.OPEN) {
            dispute.startReview();
        }
        switch (resolution) {
            case RESOLVED_BUYER -> dispute.resolveForBuyer(notes);
            case RESOLVED_SELLER -> dispute.resolveForSeller(notes);
            case CLOSED -> dispute.close(notes);
            default -> throw new IllegalArgumentException("Invalid resolution status: " + resolution);
        }
        disputeRepository.save(dispute);
    }

    @Override
    @Transactional
    public PlatformFeeConfig updatePlatformFee(BigDecimal feePercent, BigDecimal minFee,
                                               BigDecimal maxFee, UUID adminId) {
        requireAdmin(adminId);
        feeConfigRepository.findActive().ifPresent(existing -> {
            existing.deactivate();
            feeConfigRepository.save(existing);
        });
        PlatformFeeConfig config = new PlatformFeeConfig(feePercent, minFee, maxFee);
        config.setDescription("Updated by admin " + adminId);
        return feeConfigRepository.save(config);
    }

    @Override
    @Transactional(readOnly = true)
    public PlatformFeeConfig getActiveFeeConfig() {
        return feeConfigRepository.findActive()
                .orElseGet(() -> new PlatformFeeConfig(new BigDecimal("2.50"), null, null));
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehicleListingDto> getFlaggedListings() {
        return listingRepository.findByStatus(ListingStatus.FLAGGED).stream()
                .map(mapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public long countUnresolvedReports() {
        return reportRepository.countUnresolved();
    }

    private User requireAdmin(UUID adminId) {
        User admin = userRepository.findById(adminId)
                .orElseThrow(() -> new NotFoundException("User", adminId));
        if (admin.getRoles().stream().noneMatch(r -> r.name().equals("ADMIN"))) {
            throw new com.autodeals.application.exception.UnauthorizedException("Admin role required");
        }
        return admin;
    }
}
