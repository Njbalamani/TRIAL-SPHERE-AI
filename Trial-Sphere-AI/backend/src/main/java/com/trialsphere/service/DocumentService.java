
package com.trialsphere.service;
import com.trialsphere.domain.*; import com.trialsphere.exception.*; import com.trialsphere.repository.*; import org.springframework.beans.factory.annotation.Value; import org.springframework.stereotype.Service; import org.springframework.web.multipart.MultipartFile;
import java.io.*; import java.nio.file.*; import java.util.List;
@Service
public class DocumentService {
    private final DocumentRecordRepository repo; private final ResearchStudyRepository studyRepo; private final AuditService audit;
    private final Path root;
    public DocumentService(DocumentRecordRepository repo, ResearchStudyRepository studyRepo, AuditService audit, @Value("${app.docs.dir:./data/docs}") String dir){
        this.repo=repo; this.studyRepo=studyRepo; this.audit=audit; this.root=Paths.get(dir).toAbsolutePath().normalize();
        try { Files.createDirectories(root); } catch (IOException e) { throw new RuntimeException(e); }
    }
    public List<DocumentRecord> list(Long studyId){ return studyId==null? repo.findAll() : repo.findByStudyId(studyId); }
    public DocumentRecord upload(Long studyId, String name, String category, String version, String notes, MultipartFile file){
        try {
            String safeName = System.currentTimeMillis() + "_" + (file.getOriginalFilename()==null?"document":file.getOriginalFilename().replaceAll("[^a-zA-Z0-9._-]","_"));
            Path target = root.resolve(safeName);
            Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);
            DocumentRecord rec = DocumentRecord.builder().name(name!=null&&!name.isBlank()?name:file.getOriginalFilename()).category(category==null?"OTHER":category)
                    .version(version).notes(notes).path(target.toString()).contentType(file.getContentType()).sizeBytes(file.getSize()).uploadedBy("user").build();
            if (studyId != null) rec.setStudy(studyRepo.findById(studyId).orElseThrow(()->new NotFoundException("Study not found")));
            DocumentRecord saved = repo.save(rec); audit.log("UPLOAD","Document", saved.getId().toString(), saved.getName()); return saved;
        } catch (IOException e){ throw new BadRequestException("Failed to store file: "+e.getMessage()); }
    }
    public DocumentRecord get(Long id){ return repo.findById(id).orElseThrow(()->new NotFoundException("Document not found")); }
    public Path path(DocumentRecord r){ return Paths.get(r.getPath()); }
}
