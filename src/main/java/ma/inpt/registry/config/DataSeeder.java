package ma.inpt.registry.config;

import ma.inpt.registry.dao.MlModelRepository;
import ma.inpt.registry.dao.UserRepository;
import ma.inpt.registry.model.Location;
import ma.inpt.registry.model.MlModel;
import ma.inpt.registry.model.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

/** Donnees de demonstration (3 utilisateurs, 4 modeles), inserees si la base est vide. */
@Component
@ConditionalOnProperty(name = "app.seed.enabled", havingValue = "true")
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private MlModelRepository modelRepository;

    @Override
    @Transactional
    public void run(String... args) {
        if (userRepository.count() > 0) {
            return;
        }
        User yassine = user("mr", "Yassine", "Alaoui", "yassine.alaoui@example.com", "INPT",
                LocalDate.of(2001, 3, 14), "0612345678", "https://randomuser.me/api/portraits/men/11.jpg",
                new Location("Avenue Allal Al Fassi", "Rabat", "Rabat-Sale", "Maroc", "+1:00"));
        User salma = user("miss", "Salma", "Bennani", "salma.bennani@example.com", "OCP Data Lab",
                LocalDate.of(1999, 11, 2), null, "https://randomuser.me/api/portraits/women/21.jpg", null);
        User karim = user("dr", "Karim", "Idrissi", "k.idrissi@example.com", "UM6P",
                null, null, null, null);
        userRepository.saveAll(List.of(yassine, salma, karim));

        modelRepository.saveAll(List.of(
                model("resnet50-flowers", "Classification de fleurs (102 classes), fine-tuning de ResNet50",
                        "pytorch", "1.0.0", List.of("vision", "classification"), yassine),
                model("churn-xgb", "Prediction du churn client pour un operateur telecom",
                        "xgboost", "2.1.0", List.of("tabular", "classification"), salma),
                model("darija-sentiment", "Analyse de sentiment sur des tweets en darija marocaine",
                        "tensorflow", "0.3.1", List.of("nlp", "classification"), salma),
                model("house-price-rf", "Regression du prix des appartements a Casablanca",
                        "sklearn", "1.2.0", List.of("tabular", "regression"), karim)));
        log.info("Donnees de demonstration inserees : 3 utilisateurs, 4 modeles");
    }

    private static User user(String title, String first, String last, String email, String org,
                             LocalDate birth, String phone, String picture, Location location) {
        User u = new User();
        u.setTitle(title);
        u.setFirstName(first);
        u.setLastName(last);
        u.setEmail(email);
        u.setOrganization(org);
        u.setDateOfBirth(birth);
        u.setPhone(phone);
        u.setPicture(picture);
        u.setLocation(location);
        return u;
    }

    private static MlModel model(String name, String desc, String framework, String version,
                                 List<String> tags, User owner) {
        MlModel m = new MlModel();
        m.setName(name);
        m.setDescription(desc);
        m.setFramework(framework);
        m.setVersion(version);
        m.setArtifactUrl("https://storage.example.com/models/" + name + ".bin");
        m.setTags(tags);
        m.setOwner(owner);
        return m;
    }
}
