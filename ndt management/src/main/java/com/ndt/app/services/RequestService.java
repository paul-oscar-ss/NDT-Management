package com.ndt.app.services;

import com.ndt.app.models.NdtRequest;
import com.ndt.app.models.User;
import com.ndt.app.repositories.NdtRequestRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class RequestService {

    private final NdtRequestRepository requestRepository;

    public RequestService(NdtRequestRepository requestRepository) {
        this.requestRepository = requestRepository;
    }

    public NdtRequest createDraftRequest(NdtRequest request, User creator) {
        request.setRequestNo(generateRequestNo());
        request.setStatus("SAVED");
        request.setCreatedDate(LocalDateTime.now());
        request.setCreatedBy(creator);
        return requestRepository.save(request);
    }

    public NdtRequest submitRequest(Long requestId) {
        NdtRequest request = requestRepository.findById(requestId)
                .orElseThrow(() -> new IllegalArgumentException("Request not found: " + requestId));
        request.setStatus("SUBMITTED");
        return requestRepository.save(request);
    }

    public NdtRequest updateRequest(NdtRequest updatedRequest) {
        NdtRequest request = requestRepository.findById(updatedRequest.getId())
                .orElseThrow(() -> new IllegalArgumentException("Request not found: " + updatedRequest.getId()));
        
        request.setProjectName(updatedRequest.getProjectName());
        request.setComponentName(updatedRequest.getComponentName());
        request.setNdtMethod(updatedRequest.getNdtMethod());
        request.setTestObjective(updatedRequest.getTestObjective());
        request.setSpecificItemDetails(updatedRequest.getSpecificItemDetails());
        request.setPreviousNdtHistory(updatedRequest.getPreviousNdtHistory());
        request.setPreviousNdtReportNumber(updatedRequest.getPreviousNdtReportNumber());
        request.setDeviceIdentificationNumber(updatedRequest.getDeviceIdentificationNumber());
        request.setBatchNumber(updatedRequest.getBatchNumber());
        request.setDrawingSketchRefNumber(updatedRequest.getDrawingSketchRefNumber());
        request.setQuantity(updatedRequest.getQuantity());
        request.setStageOfInspection(updatedRequest.getStageOfInspection());
        request.setLocationInterfaceToTest(updatedRequest.getLocationInterfaceToTest());
        request.setEndUseEnvironment(updatedRequest.getEndUseEnvironment());
        request.setSafetyHandlingInstructions(updatedRequest.getSafetyHandlingInstructions());
        request.setRemarks(updatedRequest.getRemarks());
        request.setIndenterName(updatedRequest.getIndenterName());
        request.setIndenterDivisionName(updatedRequest.getIndenterDivisionName());
        request.setContactPhoneNumber(updatedRequest.getContactPhoneNumber());
        request.setIndenterDivisionHeadMailId(updatedRequest.getIndenterDivisionHeadMailId());
        request.setLocationOfItem(updatedRequest.getLocationOfItem());
        
        return requestRepository.save(request);
    }

    public void updateStatus(Long id, String status) {
        NdtRequest req = requestRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Request not found: " + id));
        req.setStatus(status);
        requestRepository.save(req);
    }

    public List<NdtRequest> getRequestsByUser(User user) {
        return requestRepository.findByCreatedBy(user);
    }

    public List<NdtRequest> getAllRequests() {
        return requestRepository.findAll();
    }

    public Optional<NdtRequest> getRequestById(Long id) {
        return requestRepository.findById(id);
    }

    private synchronized String generateRequestNo() {
        long count = requestRepository.count();
        return String.format("REQ-%04d", count + 1);
    }
}
