package vn.edu.ctu.unified_ooapi_gateway.service.association;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import vn.edu.ctu.unified_ooapi_gateway.dto.association.liferay.*;
import vn.edu.ctu.unified_ooapi_gateway.dto.association.ooapi.*;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

/**
 * Service for transforming Liferay data to OOAPI format
 */
@Slf4j
@Service("associationTransformService")
public class TransformService {

    /**
     * Transform Liferay Association to OOAPI format
     */
    public AssociationResponse transformAssociation(LiferayAssociationDTO liferayAssociation, Result result) {
        log.debug("Transforming association {} to OOAPI format", liferayAssociation.getAssociationID());
        
        return AssociationResponse.builder()
                .associationId(liferayAssociation.getExternalReferenceCode())
                .associationType(extractKey(liferayAssociation.getAssociationType()))
                .role(extractKey(liferayAssociation.getRole()))
                .state(extractKey(liferayAssociation.getState()))
                .remoteState(extractKey(liferayAssociation.getRemoteState()))
                .person(liferayAssociation.getPersonsERC())
                .offering(liferayAssociation.getOfferingERC())
                .result(result)
                .ext(new HashMap<>())
                .build();
    }

    /**
     * Transform Liferay Program Result to OOAPI Result
     */
    public Result transformProgramResult(LiferayProgramResultDTO dto) {
        if (dto == null) {
            log.debug("Program result is null, returning null");
            return null;
        }
        
        log.debug("Transforming program result to OOAPI format");
        
        return Result.builder()
                .state(extractKey(dto.getState()))
                .pass(extractKey(dto.getPass()))
                .comment(dto.getComment())
                .score(dto.getScore())
                .resultDate(formatDate(dto.getResultDate()))
                .studyLoad(extractKey(dto.getStudyLoad()))
                .ext(new HashMap<>())
                .build();
    }

    /**
     * Transform Liferay Course Result to OOAPI Result
     */
    public Result transformCourseResult(LiferayCourseResultDTO dto) {
        if (dto == null) {
            log.debug("Course result is null, returning null");
            return null;
        }
        
        log.debug("Transforming course result to OOAPI format");
        
        return Result.builder()
                .state(extractKey(dto.getState()))
                .pass(extractKey(dto.getPass()))
                .comment(dto.getComment())
                .score(dto.getScore())
                .resultDate(formatDate(dto.getResultDate()))
                .studyLoad(extractKey(dto.getStudyLoad()))
                .ext(new HashMap<>())
                .build();
    }

    /**
     * Transform Liferay Component Result to OOAPI Result
     */
    public Result transformComponentResult(LiferayComponentResultDTO dto) {
        if (dto == null) {
            log.debug("Component result is null, returning null");
            return null;
        }
        
        log.debug("Transforming component result to OOAPI format");
        
        return Result.builder()
                .state(extractKey(dto.getState()))
                .pass(extractKey(dto.getPass()))
                .comment(dto.getComment())
                .score(dto.getScore())
                .resultDate(formatDate(dto.getResultDate()))
                .weight(dto.getWeight())
                .ext(new HashMap<>())
                .build();
    }

    /**
     * Extract key from Liferay map object
     */
    private String extractKey(Map<String, String> map) {
        if (map == null) {
            return null;
        }
        String key = map.get("key");
        log.trace("Extracted key: {}", key);
        return key;
    }

    /**
     * Format date from ISO format to OOAPI date format (yyyy-MM-dd)
     */
    private String formatDate(String isoDate) {
        if (isoDate == null || isoDate.isEmpty()) {
            return null;
        }
        try {
            // Parse ISO date and return only the date part
            LocalDate date = LocalDate.parse(isoDate.substring(0, 10));
            String formatted = date.format(DateTimeFormatter.ISO_LOCAL_DATE);
            log.trace("Formatted date from {} to {}", isoDate, formatted);
            return formatted;
        } catch (Exception e) {
            log.warn("Failed to parse date: {}", isoDate, e);
            return isoDate;
        }
    }

    /**
     * Transform OOAPI AssociationRequest to LiferayAssociationCreateRequest
     */
    public LiferayAssociationCreateRequest transformAssociationCreateRequest(AssociationRequest request) {
        log.debug("Transforming OOAPI association request to Liferay create request");
        
        return LiferayAssociationCreateRequest.builder()
                // Không set externalReferenceCode - để Liferay tự sinh UUID
                .associationID(request.getAssociationId())
                .associationType(new KeyName(request.getAssociationType(), request.getAssociationType()))
                .role(new KeyName(request.getRole(), request.getRole()))
                .state(new KeyName(request.getState(), request.getState()))
                .remoteState(new KeyName(request.getRemoteState(), request.getRemoteState()))
                .personsERC(request.getPerson())
                .offeringERC(request.getOffering())
                .ext(request.getExt())
                .build();
    }

    /**
     * Transform OOAPI Result to Liferay ProgramResultCreateRequest
     */
    public LiferayProgramResultCreateRequest transformProgramResultCreateRequest(LiferayAssociationDTO association, Result result) {
        log.debug("Transforming OOAPI result to Liferay program result create request");
        
        return LiferayProgramResultCreateRequest.builder()
                .externalReferenceCode(association.getExternalReferenceCode() + "_program")
                .comment(result.getComment())
                .pass(result.getPass() != null ? new KeyName(result.getPass(), result.getPass()) : null)
                .associationERC(association.getExternalReferenceCode())
                .resultDate(result.getResultDate())
                .resultID(result.getResultDate() + "_program") // Generate ID
                .score(result.getScore())
                .state(result.getState() != null ? new KeyName(result.getState(), result.getState()) : null)
                .studyLoad(result.getStudyLoad() != null ? new KeyName(result.getStudyLoad(), result.getStudyLoad()) : null)
                .build();
    }

    /**
     * Transform OOAPI Result to Liferay CourseResultCreateRequest
     */
    public LiferayCourseResultCreateRequest transformCourseResultCreateRequest(LiferayAssociationDTO association, Result result) {
        log.debug("Transforming OOAPI result to Liferay course result create request");
        
        return LiferayCourseResultCreateRequest.builder()
                .externalReferenceCode(association.getExternalReferenceCode() + "_course")
                .comment(result.getComment())
                .pass(result.getPass() != null ? new KeyName(result.getPass(), result.getPass()) : null)
                .associationERC(association.getExternalReferenceCode())
                .resultDate(result.getResultDate())
                .resultID(result.getResultDate() + "_course") // Generate ID
                .score(result.getScore())
                .state(result.getState() != null ? new KeyName(result.getState(), result.getState()) : null)
                .studyLoad(result.getStudyLoad() != null ? new KeyName(result.getStudyLoad(), result.getStudyLoad()) : null)
                .build();
    }

    /**
     * Transform OOAPI Result to Liferay ComponentResultCreateRequest
     */
    public LiferayComponentResultCreateRequest transformComponentResultCreateRequest(LiferayAssociationDTO association, Result result) {
        log.debug("Transforming OOAPI result to Liferay component result create request");
        
        return LiferayComponentResultCreateRequest.builder()
                .externalReferenceCode(association.getExternalReferenceCode() + "_component")
                .comment(result.getComment())
                .pass(result.getPass() != null ? new KeyName(result.getPass(), result.getPass()) : null)
                .associationERC(association.getExternalReferenceCode())
                .resultDate(result.getResultDate())
                .resultID(result.getResultDate() + "_component") // Generate ID
                .score(result.getScore())
                .state(result.getState() != null ? new KeyName(result.getState(), result.getState()) : null)
                .weight(result.getWeight())
                .build();
    }
}
