package com.cts.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Column;

/**
 * Represents medical or clinic equipment as defined in the Resource Management module[cite: 56, 102].
 */
@Entity
@Table(name = "Equipment")
public class Equipment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long equipmentID; // 

    @Column(nullable = false)
    private String name; // 

    @Column(nullable = false)
    private String type; // 

    private String location; // 

    @Column(nullable = false)
    private String status; // 

    // Constructors
    public Equipment() {}

    // Getters and Setters
    public Long getEquipmentID() { 
        return equipmentID; 
    }
    public void setEquipmentID(Long equipmentID) { 
        this.equipmentID = equipmentID; 
    }

    public String getName() { 
        return name; 
    }
    public void setName(String name) { 
        this.name = name; 
    }

    public String getType() { 
        return type; 
    }
    public void setType(String type) { 
        this.type = type; 
    }

    public String getLocation() { 
        return location; 
    }
    public void setLocation(String location) 
    { this.location = location; 

    }

    public String getStatus() { 
        return status; 
    }
    public void setStatus(String status) { 
        this.status = status; 
    }
}