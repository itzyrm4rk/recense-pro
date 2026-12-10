package cm.recensepro.entity;

import cm.recensepro.entity.enums.Sexe;
import cm.recensepro.entity.enums.SituationMatrimoniale;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Entity
@Table(name = "person")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Person {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "numero_cni", nullable = false, unique = true, length = 20)
    private String numeroCni;

    @Column(nullable = false, length = 60)
    private String nom;

    @Column(nullable = false, length = 80)
    private String prenom;

    @Column(name = "date_naissance", nullable = false)
    private LocalDate dateNaissance;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Sexe sexe;

    @Column(length = 9)
    private String telephone;

    @Column(length = 80)
    private String profession;

    @Enumerated(EnumType.STRING)
    @Column(name = "situation_matrimoniale", length = 15)
    private SituationMatrimoniale situationMatrimoniale;

    @Column(name = "nombre_enfants")
    private Integer nombreEnfants;

    // Plusieurs personnes peuvent habiter la même localisation
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "localisation_id", nullable = false)
    private Localisation localisation;
}
