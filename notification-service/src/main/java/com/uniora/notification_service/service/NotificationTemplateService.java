package com.uniora.notification_service.service;

import com.uniora.notification_service.dto.req.NotificationTemplateFilterReq;
import com.uniora.notification_service.dto.req.NotificationTemplateReq;
import com.uniora.notification_service.dto.res.NotificationTemplateRes;
import com.uniora.notification_service.entity.NotificationTemplate;
import com.uniora.notification_service.mapper.NotificationMapper;
import com.uniora.notification_service.repo.NotificationTemplateRepository;
import com.uniora.shared_library.constants.GlobalAppConstants;
import com.uniora.shared_library.dto.res.DropdownRes;
import com.uniora.shared_library.dto.res.PaginatedRes;
import com.uniora.shared_library.exception.BadRequestException;
import com.uniora.shared_library.exception.ResourceAlreadyExistsException;
import com.uniora.shared_library.utils.EntityLookupUtil;
import com.uniora.shared_library.utils.common.AppUtil;
import com.uniora.shared_library.utils.common.LOG;
import com.uniora.shared_library.exception.InternalServerException;
import com.uniora.shared_library.utils.handler.PaginatedResHandler;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.List;

@Service
@RequiredArgsConstructor
public class NotificationTemplateService {

    private final NotificationTemplateRepository templateRepository;
    private final NotificationMapper notificationMapper;
    private final EmailService emailService;
    private final String className = this.getClass().getName();

    @Transactional
    public Long createTemplate(NotificationTemplateReq req, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        String name = req.getName().name();
        if (templateRepository.existsByName(name)) {
            throw new ResourceAlreadyExistsException("Template with name '" + name + "' already exists");
        }
        validateChannelContent(req);
        NotificationTemplate template = NotificationTemplate.builder()
                .name(name)
                .emailSubject(req.getEmailSubject())
                .emailBody(req.getEmailBody())
                .inAppBody(req.getInAppBody())
                .variables(req.getVariables())
                .description(req.getDescription())
                .build();
        return templateRepository.save(template).getId();
    }

    public NotificationTemplateRes getTemplateById(Long id, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        NotificationTemplate template = EntityLookupUtil.findByIdOrThrow(templateRepository, id, "Template");
        return mapToRes(template);
    }

    public PaginatedRes<NotificationTemplateRes> getTemplates(NotificationTemplateFilterReq req, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        return PaginatedResHandler.getPaginatedData(
                notificationMapper.getAllTemplates(
                        req.getSearchValue() == null ? "" : req.getSearchValue(),
                        req.getPagination()
                )
        );
    }

    public List<DropdownRes> getActiveTemplateDropdown(String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        return notificationMapper.getActiveTemplateDropdown();
    }

    public String previewEmail(String body, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        try {
            return emailService.buildEmailHtml(body);
        } catch (IOException e) {
            throw new InternalServerException("Failed to render email preview: " + e.getMessage());
        }
    }

    @Transactional
    public Long updateTemplate(Long id, NotificationTemplateReq req, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        validateChannelContent(req);
        NotificationTemplate template = EntityLookupUtil.findByIdOrThrow(templateRepository, id, "Template");
        template.setEmailSubject(req.getEmailSubject());
        template.setEmailBody(req.getEmailBody());
        template.setInAppBody(req.getInAppBody());
        template.setVariables(req.getVariables());
        template.setDescription(req.getDescription());
        return templateRepository.save(template).getId();
    }

    @Transactional
    public Long toggleTemplate(Long id, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        NotificationTemplate template = EntityLookupUtil.findByIdOrNew(templateRepository, id, NotificationTemplate::new);
        template.setActive(!template.isActive());
        return templateRepository.save(template).getId();
    }

    @Transactional
    public Long deleteTemplate(Long id, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        EntityLookupUtil.findByIdOrThrow(templateRepository, id, "Template");
        templateRepository.deleteById(id);
        return id;
    }

    private void validateChannelContent(NotificationTemplateReq req) {
        boolean hasEmail = req.getEmailBody() != null && !req.getEmailBody().isBlank();
        boolean hasInApp = req.getInAppBody() != null && !req.getInAppBody().isBlank();
        if (!hasEmail && !hasInApp) {
            throw new BadRequestException("Provide content for at least one channel (email body or in-app body)");
        }
    }

    private NotificationTemplateRes mapToRes(NotificationTemplate t) {
        return NotificationTemplateRes.builder()
                .id(t.getId())
                .name(t.getName())
                .emailSubject(t.getEmailSubject())
                .emailBody(t.getEmailBody())
                .inAppBody(t.getInAppBody())
                .variables(t.getVariables())
                .description(t.getDescription())
                .active(t.isActive())
                .createdDate(t.getCreatedDate())
                .modifiedDate(t.getModifiedDate())
                .build();
    }
}
