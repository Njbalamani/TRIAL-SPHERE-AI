package com.trialsphere.domain;
import jakarta.persistence.*; import lombok.*;
@Entity @Table(name="crf_fields") @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class CrfField {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne @JoinColumn(name="form_id") private CrfForm form;
 @Column(nullable=false) private String label;
 @Column(nullable=false) private String fieldKey;
 private String fieldType; // TEXT,NUMBER,DATE,SELECT,BOOLEAN,TEXTAREA
 @Column(length=2000) private String optionsCsv;
 @Builder.Default private boolean requiredField=false;
 @Builder.Default private Integer sortOrder=0;
 private String validationRule;
}
