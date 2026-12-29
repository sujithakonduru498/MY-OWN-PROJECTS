package com.school.placement;
import jakarta.persistence.*;
import java.math.BigDecimal;
@Entity @Table(name="fee_ledgers")
public class FeeLedgerEntity {
 @Id @Column(name="ledger_id",length=36) private String id;
 @Column(name="enrollment_id",nullable=false,unique=true,length=36) private String enrollmentId;
 @Column(name="annual_amount",nullable=false,precision=12,scale=2) private BigDecimal amount;
 @Column(nullable=false,length=8) private String currency;
 @Column(nullable=false,length=32) private String status;
 @Column(name="rule_version",nullable=false,length=32) private String ruleVersion;
 protected FeeLedgerEntity(){}
 FeeLedgerEntity(String id,String enrollmentId,BigDecimal amount,String currency,String status,String version){
  this.id=id;this.enrollmentId=enrollmentId;this.amount=amount;this.currency=currency;this.status=status;this.ruleVersion=version;
 }
 public String getId(){return id;} public String getEnrollmentId(){return enrollmentId;} public BigDecimal getAmount(){return amount;}
 public String getCurrency(){return currency;} public String getStatus(){return status;} public String getRuleVersion(){return ruleVersion;}
}
