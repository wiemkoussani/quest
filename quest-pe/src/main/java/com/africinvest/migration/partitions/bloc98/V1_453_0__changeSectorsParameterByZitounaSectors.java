package com.africinvest.migration.partitions.bloc98;

import com.africinvest.erp.domain.parameter.GroupIndustry;
import com.africinvest.erp.domain.parameter.Sector;
import com.africinvest.erp.repository.parameter.GroupIndustryRepository;
import com.africinvest.erp.repository.parameter.SectorRepository;
import com.africinvest.erp.service.UserManagement.IUserManagementService;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

public class V1_453_0__changeSectorsParameterByZitounaSectors extends BaseJavaMigration {

    private final IUserManagementService userManagementService = SpringUtility.getBean(
            IUserManagementService.class);

    private final SectorRepository sectorRepository = SpringUtility.getBean(
            SectorRepository.class);

    private final GroupIndustryRepository groupIndustryRepository = SpringUtility.getBean(
            GroupIndustryRepository.class);

    private static final Map<String, List<String>> sectorsMap = new LinkedHashMap<>();

    static {
        sectorsMap.put("AGRICULTURE, SYLVICULTURE ET PÊCHE", Arrays.asList(
                "Les activités agricoles",
                "Les activités de première transformation de produits agricoles et de pêche et de leur conditionnement",
                "Pêche et aquaculture",
                "Les activités de services liés à l’agriculture et à la pêche"
        ));

        sectorsMap.put("INDUSTRIES EXTRACTIVES", Arrays.asList(
                "Extraction de houille et de lignite",
                "Extraction d'hydrocarbures",
                "Extraction de minerais métalliques",
                "Autres industries extractives",
                "Services de soutien aux industries extractives"
        ));

        sectorsMap.put("INDUSTRIE MANUFACTURÈRE", Arrays.asList(
                "Industries alimentaires",
                "Fabrication de boissons",
                "Fabrication de produits à base de tabac",
                "Fabrication de textiles",
                "Industrie de l'habillement",
                "Industrie du cuir et de la chaussure",
                "Travail du bois et fabrication d'articles en bois et en liège",
                "Industrie du papier et du carton",
                "Imprimerie et reproduction d'enregistrements",
                "Cokéfaction et raffinage",
                "Industrie chimique",
                "Industrie pharmaceutique",
                "Fabrication de produits en caoutchouc et en plastique",
                "Fabrication d'autres produits minéraux non métalliques",
                "Métallurgie",
                "Fabrication de produits métalliques, à l'exception des machines et des équipements",
                "Fabrication de produits informatiques, électroniques et optiques",
                "Fabrication d'équipements électriques",
                "Fabrication de machines et équipements",
                "Industrie automobile",
                "Fabrication d'autres matériels de transport",
                "Fabrication de meubles",
                "Autres industries manufacturières",
                "Réparation et installation de machines et d'équipements"
        ));
        sectorsMap.put(
                "PRODUCTION ET DISTRIBUTION D'ÉLECTRICITÉ, DE GAZ, DE VAPEUR ET D'AIR CONDITIONNÉ",
                Collections.singletonList("Production et distribution d'électricité, de gaz, de vapeur et d'air conditionné")
        );
        sectorsMap.put(
                "PRODUCTION ET DISTRIBUTION D'EAU ; ASSAINISSEMENT, GESTION DES DÉCHETS ET DÉPOLLUTION",
                Arrays.asList(
                        "Captage, traitement et distribution d'eau",
                        "Collecte et traitement des eaux usées",
                        "Collecte, traitement et élimination des déchets ; Valorisation des dechets",
                        "Dépollution et autres services de gestion des déchets"
                )
        );
        sectorsMap.put(
                "CONSTRUCTION",
                Arrays.asList(
                        "Construction de bâtiments",
                        "Génie civil",
                        "Travaux de construction spécialisés"
                )
        );
        sectorsMap.put(
                "COMMERCE ; RÉPARATION D'AUTOMOBILES ET DE MOTOCYCLES",
                Arrays.asList(
                        "Commerce et réparation d'automobiles et de motocycles",
                        "Commerce de gros, à l'exception des automobiles et des motocycles",
                        "Commerce de détail, à l'exception des automobiles et des motocycles"
                )
        );
        sectorsMap.put(
                "TRANSPORTS ET ENTREPOSAGE",
                Arrays.asList(
                        "Transports terrestres et transport par conduites",
                        "Transports par eau",
                        "Transports aériens",
                        "Entreposage et services auxiliaires des transports",
                        "Activités de poste et de courrier"
                )
        );
        sectorsMap.put(
                "HÉBERGEMENT ET RESTAURATION",
                Arrays.asList(
                        "Hébergement",
                        "Restauration"
                )
        );

        sectorsMap.put(
                "INFORMATION ET COMMUNICATION",
                Arrays.asList(
                        "Édition",
                        "Production de films cinématographiques, de vidéo et de programmes de télévision ; enregistrement sonore et édition musicale",
                        "Programmation et diffusion",
                        "Télécommunications",
                        "Programmation, conseil et autres activités informatiques",
                        "Services d'information"
                )
        );

        sectorsMap.put(
                "ACTIVITÉS FINANCIÈRES ET D'ASSURANCE",
                Arrays.asList(
                        "Activités des services financiers, hors assurance et caisses de retraite",
                        "Assurance",
                        "Activités auxiliaires de services financiers et d'assurance"
                )
        );

        sectorsMap.put(
                "ACTIVITÉS IMMOBILIÈRES",
                Collections.singletonList(
                        "Activités immobilières"
                )
        );

        sectorsMap.put(
                "ACTIVITÉS SPÉCIALISÉES, SCIENTIFIQUES ET TECHNIQUES",
                Arrays.asList(
                        "Activités juridiques et comptables",
                        "Activités des sièges sociaux ; conseil de gestion",
                        "Activités d'architecture et d'ingénierie ; activités de contrôle et analyses techniques",
                        "Recherche-développement scientifique",
                        "Publicité et études de marché",
                        "Autres activités spécialisées, scientifiques et techniques",
                        "Activités vétérinaires"
                )
        );
        sectorsMap.put(
                "ACTIVITÉS DE SERVICES ADMINISTRATIFS ET DE SOUTIEN",
                Arrays.asList(
                        "Activités de location et location-bail",
                        "Activités liées à l'emploi",
                        "Activités des agences de voyage, voyagistes, services de réservation et activités connexes",
                        "Enquêtes et sécurité",
                        "Services relatifs aux bâtiments et aménagement paysager",
                        "Activités administratives et autres activités de soutien aux entreprises"
                )
        );

        sectorsMap.put(
                "ENSEIGNEMENT",
                Collections.singletonList(
                        "Enseignement"
                )
        );

        sectorsMap.put(
                "SANTÉ HUMAINE ET ACTION SOCIALE",
                Arrays.asList(
                        "Activités pour la santé humaine",
                        "Hébergement médicalisé",
                        "Action sociale sans hébergement"
                )
        );
    }
    @Override
    @Transactional
    public  void migrate(Context context) throws Exception {
        String client = userManagementService.getClient();
        if (client.equals("zitouna")) {
            List<Sector> sectors = new ArrayList<>();
            List<GroupIndustry> groups = new ArrayList<>();
            int sectorSortRank=0;


            this.disableAllExistingPrimaryAndSecondarySectorsParameters();

            for (Map.Entry<String, List<String>> entry : sectorsMap.entrySet()) {
                sectorSortRank++;
                String key = entry.getKey();
                Sector sector = new Sector();
                sector.setName(key);
                sector.setActive(true);
                sector.setSortRank(sectorSortRank);
                sectors.add(sector);

                List<String> groupIndustryNames = entry.getValue();
                int groupSortRank=0;
                for (String groupIndustryName : groupIndustryNames)
                 {
                    groupSortRank++;
                    GroupIndustry group = new GroupIndustry();
                    group.setName(groupIndustryName);
                    group.setActive(true);
                    group.setSortRank(groupSortRank);
                    group.setSector(sector);

                    groups.add(group);

                };

            }

            sectorRepository.saveAll(sectors);
            groupIndustryRepository.saveAll(groups);

        }
    }
    private void disableAllExistingPrimaryAndSecondarySectorsParameters() {
        List<Sector> sectorsToBeDisabled = new ArrayList<>();
        List<Sector> activeSectors = sectorRepository.findByActive(true);
        activeSectors.forEach(sector -> {
            if(sectorsMap.containsKey(sector.getName())) {
                sectorsMap.remove(sector.getName());
            }
            else
            {
                sector.setActive(false);
                sectorsToBeDisabled.add(sector);
            }
        });
        sectorRepository.saveAll(sectorsToBeDisabled);
    }
}