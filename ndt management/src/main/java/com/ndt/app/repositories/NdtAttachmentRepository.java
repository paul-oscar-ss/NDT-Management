package com.ndt.app.repositories;

import com.ndt.app.models.NdtAttachment;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NdtAttachmentRepository extends JpaRepository<NdtAttachment, Long> {
}
