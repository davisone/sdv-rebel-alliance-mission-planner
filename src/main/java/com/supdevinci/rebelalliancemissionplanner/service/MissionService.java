package com.supdevinci.rebelalliancemissionplanner.service;

import java.util.List;
import java.util.UUID;

import com.supdevinci.rebelalliancemissionplanner.exception.ElementIntrouvableException;
import com.supdevinci.rebelalliancemissionplanner.exception.EquipageTropNombreuxException;
import com.supdevinci.rebelalliancemissionplanner.exception.LimiteMissionsAtteinteException;
import com.supdevinci.rebelalliancemissionplanner.exception.MissionDejaTermineeException;
import com.supdevinci.rebelalliancemissionplanner.exception.VaisseauDejaEngageException;
import com.supdevinci.rebelalliancemissionplanner.model.Mission;
import com.supdevinci.rebelalliancemissionplanner.model.Personnage;
import com.supdevinci.rebelalliancemissionplanner.model.Planete;
import com.supdevinci.rebelalliancemissionplanner.model.StatutMission;
import com.supdevinci.rebelalliancemissionplanner.model.Vaisseau;
import com.supdevinci.rebelalliancemissionplanner.repository.MissionRepository;
import com.supdevinci.rebelalliancemissionplanner.repository.PersonnageRepository;
import com.supdevinci.rebelalliancemissionplanner.repository.PlaneteRepository;
import com.supdevinci.rebelalliancemissionplanner.repository.VaisseauRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class MissionService {

    private static final Logger LOG = LoggerFactory.getLogger(MissionService.class);

    private final PlaneteRepository planeteRepository;
    private final VaisseauRepository vaisseauRepository;
    private final PersonnageRepository personnageRepository;
    private final MissionRepository missionRepository;
    private final int limiteMissionsEnCours;

    // Injection par constructeur : Spring fournit les repositories, un test peut les passer à la main.
    // La limite de R6 vient de application.yml (4 si la propriété est absente)
    public MissionService(PlaneteRepository planeteRepository, VaisseauRepository vaisseauRepository,
            PersonnageRepository personnageRepository, MissionRepository missionRepository,
            @Value("${alliance.missions.limite-en-cours:4}") int limiteMissionsEnCours) {
        this.planeteRepository = planeteRepository;
        this.vaisseauRepository = vaisseauRepository;
        this.personnageRepository = personnageRepository;
        this.missionRepository = missionRepository;
        this.limiteMissionsEnCours = limiteMissionsEnCours;
    }

    public Mission creer(String nom, int planeteId, int vaisseauId, List<Integer> equipageIds) {
        // R1 : la planète, le vaisseau et chaque membre d'équipage doivent exister dans le catalogue
        Planete planete = planeteRepository.findById(planeteId)
                .orElseThrow(() -> new ElementIntrouvableException("Planète", planeteId));
        Vaisseau vaisseau = vaisseauRepository.findById(vaisseauId)
                .orElseThrow(() -> new ElementIntrouvableException("Vaisseau", vaisseauId));
        List<Personnage> equipage = equipageIds.stream()
                .map(id -> personnageRepository.findById(id)
                        .orElseThrow(() -> new ElementIntrouvableException("Personnage", id)))
                .toList();

        // R2 : la capacité compte seulement les passagers, le pilote s'ajoute en plus (+1)
        if (equipage.size() > vaisseau.capacitePassagers() + 1) {
            throw new EquipageTropNombreuxException(vaisseau, equipage.size());
        }

        // R6 : pas plus de missions non terminées que la limite. Vérifiée avant R3 : la limite concerne
        // toute l'Alliance, quel que soit le vaisseau demandé
        long missionsEnCours = missionRepository.findAll().stream()
                .filter(existante -> existante.statut() != StatutMission.TERMINEE)
                .count();
        if (missionsEnCours >= limiteMissionsEnCours) {
            throw new LimiteMissionsAtteinteException(limiteMissionsEnCours);
        }

        // R3 : on compare les ids et pas les objets, le vaisseau pourra venir de SWAPI au jour 3.
        // Depuis R5, une mission terminée libère son vaisseau : seules les missions non terminées comptent
        for (Mission existante : missionRepository.findAll()) {
            if (existante.vaisseau().id() == vaisseauId && existante.statut() != StatutMission.TERMINEE) {
                throw new VaisseauDejaEngageException(vaisseau, existante);
            }
        }

        // L'id est généré ici, pas par le stockage : il reste le même quel que soit le stockage utilisé
        Mission mission = new Mission(UUID.randomUUID(), nom, planete, vaisseau, equipage, StatutMission.PLANIFIEE);
        Mission creee = missionRepository.save(mission);
        LOG.info("Mission {} créée", creee.id());
        return creee;
    }

    public Mission trouver(UUID id) {
        return missionRepository.findById(id)
                .orElseThrow(() -> new ElementIntrouvableException("Mission", id));
    }

    // R5 : une mission planifiée peut être terminée, une seule fois
    public Mission terminer(UUID id) {
        Mission mission = trouver(id);
        if (mission.statut() == StatutMission.TERMINEE) {
            throw new MissionDejaTermineeException(mission);
        }
        // Le record est immuable : save remplace l'ancienne version, puisque l'id est le même
        Mission terminee = missionRepository.save(mission.avecStatut(StatutMission.TERMINEE));
        LOG.info("Mission {} terminée", id);
        return terminee;
    }

    public List<Mission> lister() {
        return missionRepository.findAll();
    }
}
