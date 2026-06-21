package com.uniora.ems.service;

import com.uniora.ems.dto.req.CurrencyReq;
import com.uniora.ems.dto.req.MasterDataReq;
import com.uniora.ems.dto.res.CurrencyRes;
import com.uniora.ems.dto.res.MasterDataRes;
import com.uniora.ems.entity.Currency;
import com.uniora.ems.entity.EventCategory;
import com.uniora.ems.entity.EventType;
import com.uniora.ems.entity.MasterDataEntity;
import com.uniora.ems.entity.SeatType;
import com.uniora.ems.entity.TicketCategory;
import com.uniora.ems.entity.VenueType;
import com.uniora.ems.mapper.MasterDataMapper;
import com.uniora.ems.repo.CurrencyRepository;
import com.uniora.ems.repo.EventCategoryRepository;
import com.uniora.ems.repo.EventTypeRepository;
import com.uniora.ems.repo.MasterDataRepo;
import com.uniora.ems.repo.SeatTypeRepository;
import com.uniora.ems.repo.TicketCategoryRepository;
import com.uniora.ems.repo.VenueTypeRepository;
import com.uniora.shared_library.constants.GlobalAppConstants;
import com.uniora.shared_library.dto.req.SearchFilter;
import com.uniora.shared_library.dto.res.PaginatedRes;
import com.uniora.shared_library.exception.ResourceAlreadyExistsException;
import com.uniora.shared_library.utils.EntityLookupUtil;
import com.uniora.shared_library.utils.common.AppUtil;
import com.uniora.shared_library.utils.common.LOG;
import com.uniora.shared_library.utils.common.NullAwareBeanUtils;
import com.uniora.shared_library.utils.handler.PaginatedResHandler;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;

@Service
@RequiredArgsConstructor
public class MasterDataService {

    private final EventTypeRepository eventTypeRepository;
    private final EventCategoryRepository eventCategoryRepository;
    private final VenueTypeRepository venueTypeRepository;
    private final SeatTypeRepository seatTypeRepository;
    private final TicketCategoryRepository ticketCategoryRepository;
    private final CurrencyRepository currencyRepository;
    private final NullAwareBeanUtils nullAwareBeanUtils;
    private final String className = this.getClass().getName();

    // ---------- Event Type ----------

    @Transactional
    public Long saveEventType(MasterDataReq req, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        return saveGeneric(eventTypeRepository, EventType::new, req, "Event type");
    }

    public Long toggleEventType(Long id, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        return toggleGeneric(eventTypeRepository, id, "Event type");
    }

    public MasterDataRes getEventTypeById(Long id, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        return getByIdGeneric(eventTypeRepository, id, "Event type", MasterDataMapper::toRes);
    }

    public PaginatedRes<MasterDataRes> listEventTypes(SearchFilter req, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        return listGeneric(eventTypeRepository, req, MasterDataMapper::toRes);
    }

    public List<MasterDataRes> getActiveEventTypes(String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        return getActiveGeneric(eventTypeRepository, MasterDataMapper::toRes);
    }

    // ---------- Event Category ----------

    @Transactional
    public Long saveEventCategory(MasterDataReq req, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        return saveGeneric(eventCategoryRepository, EventCategory::new, req, "Event category");
    }

    public Long toggleEventCategory(Long id, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        return toggleGeneric(eventCategoryRepository, id, "Event category");
    }

    public MasterDataRes getEventCategoryById(Long id, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        return getByIdGeneric(eventCategoryRepository, id, "Event category", MasterDataMapper::toRes);
    }

    public PaginatedRes<MasterDataRes> listEventCategories(SearchFilter req, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        return listGeneric(eventCategoryRepository, req, MasterDataMapper::toRes);
    }

    public List<MasterDataRes> getActiveEventCategories(String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        return getActiveGeneric(eventCategoryRepository, MasterDataMapper::toRes);
    }

    // ---------- Venue Type ----------

    @Transactional
    public Long saveVenueType(MasterDataReq req, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        return saveGeneric(venueTypeRepository, VenueType::new, req, "Venue type");
    }

    public Long toggleVenueType(Long id, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        return toggleGeneric(venueTypeRepository, id, "Venue type");
    }

    public MasterDataRes getVenueTypeById(Long id, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        return getByIdGeneric(venueTypeRepository, id, "Venue type", MasterDataMapper::toRes);
    }

    public PaginatedRes<MasterDataRes> listVenueTypes(SearchFilter req, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        return listGeneric(venueTypeRepository, req, MasterDataMapper::toRes);
    }

    public List<MasterDataRes> getActiveVenueTypes(String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        return getActiveGeneric(venueTypeRepository, MasterDataMapper::toRes);
    }

    // ---------- Seat Type ----------

    @Transactional
    public Long saveSeatType(MasterDataReq req, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        return saveGeneric(seatTypeRepository, SeatType::new, req, "Seat type");
    }

    public Long toggleSeatType(Long id, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        return toggleGeneric(seatTypeRepository, id, "Seat type");
    }

    public MasterDataRes getSeatTypeById(Long id, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        return getByIdGeneric(seatTypeRepository, id, "Seat type", MasterDataMapper::toRes);
    }

    public PaginatedRes<MasterDataRes> listSeatTypes(SearchFilter req, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        return listGeneric(seatTypeRepository, req, MasterDataMapper::toRes);
    }

    public List<MasterDataRes> getActiveSeatTypes(String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        return getActiveGeneric(seatTypeRepository, MasterDataMapper::toRes);
    }

    // ---------- Ticket Category ----------

    @Transactional
    public Long saveTicketCategory(MasterDataReq req, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        return saveGeneric(ticketCategoryRepository, TicketCategory::new, req, "Ticket category");
    }

    public Long toggleTicketCategory(Long id, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        return toggleGeneric(ticketCategoryRepository, id, "Ticket category");
    }

    public MasterDataRes getTicketCategoryById(Long id, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        return getByIdGeneric(ticketCategoryRepository, id, "Ticket category", MasterDataMapper::toRes);
    }

    public PaginatedRes<MasterDataRes> listTicketCategories(SearchFilter req, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        return listGeneric(ticketCategoryRepository, req, MasterDataMapper::toRes);
    }

    public List<MasterDataRes> getActiveTicketCategories(String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        return getActiveGeneric(ticketCategoryRepository, MasterDataMapper::toRes);
    }

    // ---------- Currency ----------

    @Transactional
    public Long saveCurrency(CurrencyReq req, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        Currency currency;
        if (req.getId() != null) {
            currency = EntityLookupUtil.findInactiveByIdOrThrow(currencyRepository, req.getId(), "Currency");
            if (!currency.getCode().equalsIgnoreCase(req.getCode())) {
                currencyRepository.findByCodeIgnoreCase(req.getCode()).ifPresent(existing -> {
                    if (!existing.getId().equals(req.getId())) {
                        throw new ResourceAlreadyExistsException("Currency already exists");
                    }
                });
            }
            if (req.isDefault() && !currency.isDefault()) {
                clearExistingDefaultCurrency();
            }
        } else {
            if (currencyRepository.findByCodeIgnoreCase(req.getCode()).isPresent()) {
                throw new ResourceAlreadyExistsException("Currency already exists");
            }
            if (req.isDefault()) {
                clearExistingDefaultCurrency();
            }
            currency = new Currency();
        }
        nullAwareBeanUtils.copyNonNullProperties(req, currency);
        currency.setCode(req.getCode().toUpperCase());
        return currencyRepository.save(currency).getId();
    }

    public Long toggleCurrency(Long id, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        Currency currency = EntityLookupUtil.findInactiveByIdOrThrow(currencyRepository, id, "Currency");
        currency.setActive(!currency.isActive());
        return currencyRepository.save(currency).getId();
    }

    public CurrencyRes getCurrencyById(Long id, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        Currency currency = EntityLookupUtil.findInactiveByIdOrThrow(currencyRepository, id, "Currency");
        return MasterDataMapper.toRes(currency);
    }

    public PaginatedRes<CurrencyRes> listCurrencies(SearchFilter req, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        Specification<Currency> spec = nameSpec(req.getSearchValue(), "name");
        Pageable pageable = PageRequest.of(req.getPage(), req.getSize(), Sort.by("name").ascending());
        Page<CurrencyRes> page = currencyRepository.findAll(spec, pageable).map(MasterDataMapper::toRes);
        return PaginatedResHandler.getPaginatedDataV1(page);
    }

    public List<CurrencyRes> getActiveCurrencies(String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        return currencyRepository.findAll().stream()
                .sorted(Comparator.comparing(Currency::getCode))
                .map(MasterDataMapper::toRes)
                .toList();
    }

    private void clearExistingDefaultCurrency() {
        currencyRepository.findAllNonActiveAndActive().stream()
                .filter(Currency::isDefault)
                .forEach(c -> {
                    c.setDefault(false);
                    currencyRepository.save(c);
                });
    }

    // ---------- Generic helpers (shared-shape master data: EventType, EventCategory, VenueType, SeatType, TicketCategory) ----------

    private <T extends MasterDataEntity> Long saveGeneric(MasterDataRepo<T> repo, Supplier<T> factory, MasterDataReq req, String entityName) {
        T entity;
        if (req.getId() != null) {
            entity = EntityLookupUtil.findInactiveByIdOrThrow(repo, req.getId(), entityName);
            if (!entity.getName().equalsIgnoreCase(req.getName())) {
                repo.findByNameIgnoreCase(req.getName()).ifPresent(existing -> {
                    if (!existing.getId().equals(req.getId())) {
                        throw new ResourceAlreadyExistsException(entityName + " already exists");
                    }
                });
            }
        } else {
            if (repo.findByNameIgnoreCase(req.getName()).isPresent()) {
                throw new ResourceAlreadyExistsException(entityName + " already exists");
            }
            entity = factory.get();
        }
        nullAwareBeanUtils.copyNonNullProperties(req, entity);
        if (req.getDisplayOrder() != null) {
            entity.setDisplayOrder(req.getDisplayOrder());
        }
        return (Long) repo.save(entity).getId();
    }

    private <T extends MasterDataEntity> Long toggleGeneric(MasterDataRepo<T> repo, Long id, String entityName) {
        T entity = EntityLookupUtil.findInactiveByIdOrThrow(repo, id, entityName);
        entity.setActive(!entity.isActive());
        return (Long) repo.save(entity).getId();
    }

    private <T extends MasterDataEntity> MasterDataRes getByIdGeneric(MasterDataRepo<T> repo, Long id, String entityName, Function<T, MasterDataRes> mapper) {
        T entity = EntityLookupUtil.findInactiveByIdOrThrow(repo, id, entityName);
        return mapper.apply(entity);
    }

    private <T extends MasterDataEntity> PaginatedRes<MasterDataRes> listGeneric(MasterDataRepo<T> repo, SearchFilter req, Function<T, MasterDataRes> mapper) {
        Specification<T> spec = nameSpec(req.getSearchValue(), "name");
        Pageable pageable = PageRequest.of(req.getPage(), req.getSize(), Sort.by("displayOrder").ascending());
        Page<MasterDataRes> page = repo.findAll(spec, pageable).map(mapper);
        return PaginatedResHandler.getPaginatedDataV1(page);
    }

    private <T extends MasterDataEntity> List<MasterDataRes> getActiveGeneric(MasterDataRepo<T> repo, Function<T, MasterDataRes> mapper) {
        return repo.findAll().stream()
                .sorted(Comparator.comparingInt(MasterDataEntity::getDisplayOrder))
                .map(mapper)
                .toList();
    }

    private <E> Specification<E> nameSpec(String searchValue, String fieldName) {
        return (root, query, cb) -> {
            if (searchValue == null || searchValue.isBlank()) {
                return cb.conjunction();
            }
            return cb.like(cb.lower(root.get(fieldName)), "%" + searchValue.toLowerCase() + "%");
        };
    }
}
