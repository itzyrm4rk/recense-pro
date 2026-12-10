package cm.recensepro.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "localisation",
        uniqueConstraints = @UniqueConstraint(
                columnNames = {"region", "departement", "arrondissement", "quartier"}))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Localisation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 50)
    private String region;

    @Column(nullable = false, length = 80)
    private String departement;

    @Column(nullable = false, length = 80)
    private String arrondissement;

    @Column(nullable = false, length = 100)
    private String quartier;
}
