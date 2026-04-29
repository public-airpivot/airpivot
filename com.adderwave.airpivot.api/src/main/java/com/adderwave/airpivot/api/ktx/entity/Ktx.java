package com.adderwave.airpivot.api.ktx.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name="ktx_fare")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Ktx {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name="fidx")
	private Integer fidx;
	
	@Column(name="froute", length = 150, nullable = false)
	private String froute;
	
	@Column(name="fstart", length = 50, nullable = false)
	private String fstart;
	
	@Column(name="fend", length = 50, nullable = false)
	private String fend;
	
	@Column(name="fstandard")
	private Integer fstandard;
	
	@Column(name="fsuperior")
	private Integer fsuperior;
	
	@Column(name="fspecial")
	private Integer fspecial;
	
	@JsonIgnore
	@OneToMany(mappedBy = "fidx", cascade = CascadeType.ALL)
	private java.util.List<KtxSchedule> schedules;
}
