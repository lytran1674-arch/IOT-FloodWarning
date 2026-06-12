package net.javaguides.ems_backend.area;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "areas")
public class Area {

    @Id
    @Column(name = "area_id", length = 50)
    private String areaId;

    @Column(name = "tenkhuvuc", nullable = false)
    private String tenKhuVuc;

    @Column(name = "mota")
    private String mota;

    @Column(name = "parent_id")
    private String parentId;

    @Column(name = "level")
    private Integer level;

    @Column(name = "lat")
    private Double lat;

    @Column(name = "lon")
    private Double lon;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
