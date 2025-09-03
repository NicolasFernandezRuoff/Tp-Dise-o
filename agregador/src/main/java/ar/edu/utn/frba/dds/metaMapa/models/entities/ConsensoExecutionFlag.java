package ar.edu.utn.frba.dds.metaMapa.models.entities;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

@Getter
@Setter
@Builder
public class ConsensoExecutionFlag {
    
    private String id;
    private boolean executeConsenso;
    private String requestedBy; // ID del admin que solicitó la ejecución
    private Date requestedAt;
    private Date lastExecutedAt;
    private String status; // PENDING, EXECUTING, COMPLETED, ERROR
    private String errorMessage;
    
    public ConsensoExecutionFlag() {
        this.id = "consensus_execution_flag";
        this.executeConsenso = false;
        this.status = "IDLE";
    }
    
    public ConsensoExecutionFlag(String id, boolean executeConsenso, String requestedBy, 
                               Date requestedAt, Date lastExecutedAt, String status, String errorMessage) {
        this.id = id;
        this.executeConsenso = executeConsenso;
        this.requestedBy = requestedBy;
        this.requestedAt = requestedAt;
        this.lastExecutedAt = lastExecutedAt;
        this.status = status;
        this.errorMessage = errorMessage;
    }
    
    public void markAsRequested(String adminId) {
        this.executeConsenso = true;
        this.requestedBy = adminId;
        this.requestedAt = new Date();
        this.status = "PENDING";
        this.errorMessage = null;
    }
    
    public void markAsExecuting() {
        this.status = "EXECUTING";
    }
    
    public void markAsCompleted() {
        this.executeConsenso = false;
        this.status = "COMPLETED";
        this.lastExecutedAt = new Date();
        this.errorMessage = null;
    }
    
    public void markAsError(String error) {
        this.executeConsenso = false;
        this.status = "ERROR";
        this.errorMessage = error;
    }
}
