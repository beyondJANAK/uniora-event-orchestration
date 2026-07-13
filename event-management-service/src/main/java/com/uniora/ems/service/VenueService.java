package com.uniora.ems.service;

import com.uniora.ems.dto.req.VenueReq;
import com.uniora.ems.dto.res.VenueRes;
import com.uniora.ems.entity.Venue;
import com.uniora.ems.mapper.VenueMapper;
import com.uniora.ems.repo.VenueRepository;
import com.uniora.ems.repo.VenueTypeRepository;
import com.uniora.shared_library.config.auditing.AuthenticatedUser;
import com.uniora.shared_library.constants.GlobalAppConstants;
import com.uniora.shared_library.dto.req.SearchFilter;
import com.uniora.shared_library.dto.res.PaginatedRes;
import com.uniora.shared_library.exception.AccessDeniedException;
import com.uniora.shared_library.exception.ResourceNotFoundException;
import com.uniora.shared_library.utils.EntityLookupUtil;
import com.uniora.shared_library.utils.common.AppUtil;
import com.uniora.shared_library.utils.common.LOG;
import com.uniora.shared_library.utils.common.NullAwareBeanUtils;
import com.uniora.shared_library.utils.handler.PaginatedResHandler;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class VenueService {

    private final VenueRepository venueRepository;
    private final VenueTypeRepository venueTypeRepository;
    private final VenueMapper venueMapper;
    private final NullAwareBeanUtils nullAwareBeanUtils;
    private final AuthenticatedUser authenticatedUser;
    private final String className = this.getClass().getName();

    @Transactional
    public Long saveVenue(VenueReq req, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        EntityLookupUtil.findByIdOrThrow(venueTypeRepository, req.getVenueTypeId(), "Venue type");

        Venue venue;
        if (req.getId() != null) {
            venue = EntityLookupUtil.findByIdOrThrow(venueRepository, req.getId(), "Venue");
            assertOwnership(venue, "edit");
        } else {
            venue = new Venue();
            venue.setOrganizerId(authenticatedUser.getId());
        }
        nullAwareBeanUtils.copyNonNullProperties(req, venue);
        return venueRepository.save(venue).getId();
    }

    public Long deleteVenue(Long id, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        Venue venue = EntityLookupUtil.findByIdOrThrow(venueRepository, id, "Venue");
        assertOwnership(venue, "delete");
        venueRepository.deleteById(id);
        return id;
    }

    public VenueRes getVenueById(Long id, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        return venueMapper.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Venue not found"));
    }

    public PaginatedRes<VenueRes> getMyVenues(SearchFilter req, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        return PaginatedResHandler.getPaginatedData(venueMapper.getMyVenues(authenticatedUser.getId(), req.getSearchValue(), req.getPagination()));
    }

    public PaginatedRes<VenueRes> searchVenues(SearchFilter req, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        return PaginatedResHandler.getPaginatedData(venueMapper.searchActiveVenues(authenticatedUser.getId(), req.getSearchValue(), req.getPagination()));
    }

    private void assertOwnership(Venue venue, String action) {
        if (!venue.getOrganizerId().equals(authenticatedUser.getId())) {
            throw new AccessDeniedException("You can only " + action + " your own venues");
        }
    }
}
