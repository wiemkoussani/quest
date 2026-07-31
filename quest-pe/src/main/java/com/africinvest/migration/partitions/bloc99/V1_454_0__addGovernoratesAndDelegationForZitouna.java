package com.africinvest.migration.partitions.bloc99;

import com.africinvest.erp.domain.parameter.Delegation;
import com.africinvest.erp.domain.parameter.OtherGovernorate;
import com.africinvest.erp.repository.parameter.DelegationRepository;
import com.africinvest.erp.repository.parameter.OtherGovernorateRepository;
import com.africinvest.erp.service.UserManagement.IUserManagementService;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class V1_454_0__addGovernoratesAndDelegationForZitouna extends BaseJavaMigration {

    private final IUserManagementService userManagementService = SpringUtility.getBean(IUserManagementService.class);
    private final OtherGovernorateRepository governorateRepository = SpringUtility.getBean(OtherGovernorateRepository.class);
    private final DelegationRepository delegationRepository = SpringUtility.getBean(DelegationRepository.class);


    private static final Map<String, List<String>> governorateMap = new LinkedHashMap<>();

    static {
        governorateMap.put("Ariana", List.of("Ariana Ville", "Ettadhamen", "Kalâat Andalous", "La Soukra", "M'nihla", "Raoued", "Sidi Thabet"));

        governorateMap.put("Béja", List.of("Béja", "Medjez El Bab", "Béja Nord", "Béja Sud", "Teboursouk", "Tibar", "Testour", "Goubellat", "Nefza", "Amdoun"));

        governorateMap.put("Ben Arous", List.of("Bou Mhel", "El Mourouj", "Ezzahra", "Fouchana", "Hammam Chat", "Hammam Lif", "M'hamdia", "Medina Jedida", "Megrine", "Mornag", "Rades"));
        governorateMap.put("Bizerte", List.of("Bizerte Nord", "Bizerte Sud", "El Alia", "Ghar El Melh", "Ghézala", "Jarzouna", "Djoumine", "Mateur", "Menzel Bourguiba", "Menzel Jemil", "Ras Jebel", "Sedjnane", "Tinja", "Utique"));

        governorateMap.put("Gabès", List.of("El Hamma", "Gabes Medina", "Gabes Ouest", "Gabes Sud", "Ghannouch", "Mareth", "Matmata", "Nouvelle Matmata", "Menzel El Habib", "Métouia", "Dekhilet Toujane"));

        governorateMap.put("Gafsa", List.of("Gafsa Nord", "Gafsa Sud", "Sidi Aich", "El Ksar", "Oum El Araies", "Redeyef", "Metlaoui", "Mdhila", "El Guetar", "Belkhir", "Sned", "Sidi Boubaker", "Zanouch"));
        governorateMap.put("Jendouba", List.of("Jendouba", "Jendouba Nord", "Bou Salem", "Tabarka", "Aïn Draham", "Fernana", "Ghardimaou", "Oued Meliz", "Balta Bou Aouane"));

        governorateMap.put("Kairouan", List.of("Kairouan Nord", "Kairouan Sud", "Echbika", "Sbikha", "Haffouz", "Hajeb El Ayoun", "Nasrallah", "Echrarda", "Bouhajla", "El Oueslatia", "El Alaâ", "Ain Jloula", "Menzel Mhiri"));

        governorateMap.put("Kasserine", List.of("Kasserine Nord", "Kasserine Sud", "Ezzouhour", "Hassi El Frid", "Sbeitla", "Sbiba", "Djedeliane", "El Ayoun", "Thala", "Hidra", "Foussana", "Feriana", "Mejel Bel Abbès"));
        governorateMap.put("Kébili", List.of("Kébili Sud", "Kébili Nord", "Souk El Ahad", "Douz Nord", "Douz Sud", "El Faouar", "Réjim Maatoug"));

        governorateMap.put("La Manouba", List.of("Borj El Amri", "Djedeida", "Douar Hicher", "El Battan", "La Manouba", "Mornaguia", "Oued Ellil", "Tebourba"));

        governorateMap.put("Le Kef", List.of("Dahmani", "Djérissa", "El Ksour", "Sers", "Kalaât Khasba", "Kalaât Sénan", "Kef Est", "Kef Ouest", "Nebeur", "Sakiet Sidi Youssef", "Tajerouine", "Touiref"));

        governorateMap.put("Mahdia", List.of("Bou Merdes", "Chebba", "Chorbane", "El Jem", "Essouassi", "Hébira", "Ksour Essef", "Mahdia", "Melloulèche", "Ouled Chamekh", "Sidi Alouane"));

        governorateMap.put("Médenine", List.of("Ben Guerdane", "Béni Khedeche", "Djerba - Ajim", "Djerba - Houmt Souk", "Djerba - Midoun", "Médenine Nord", "Médenine Sud", "Sidi Makhlouf", "Zarzis"));
        governorateMap.put("Monastir", List.of("Bekalta", "Bembla", "Béni Hassen", "Jemmal", "Ksar Hellal", "Ksibet El-Médiouni", "Moknine", "Monastir", "Ouerdanine", "Sahline", "Sayada – Lamta – Bou Hajar", "Téboulba", "Zéramdine"));

        governorateMap.put("Nabeul", List.of("Béni Khalled", "Béni Khiar", "Bou Argoub", "Dar Châabane El Fehri", "El Haouaria", "El Mida", "Grombalia", "Hammam El Guezaz", "Hammamet", "Kélibia", "Korba", "Menzel Bouzelfa", "Menzel Temime", "Nabeul", "Soliman", "Takelsa"));

        governorateMap.put("Sfax", List.of("Agareb", "Bir Ali Ben Khalifa", "El Amra", "El Hancha", "El Ghraiba", "Djebeniana", "Kerkennah", "Mahrès", "Menzel Chaker", "Sakiet Eddaïer", "Sakiet Ezzit", "Sfax Ouest", "Sfax Sud", "Sfax Ville", "Skhira", "Tina"));

        governorateMap.put("Sidi Bouzid", List.of("Bir El Hafey", "Cebalet Ouled Asker", "Jilma", "Meknassy", "Menzel Bouzaïenn", "Mezzouna", "Ouled Haffouz", "Regueb", "Sidi Ali Ben Aoûn", "Sidi Bouzid Est", "Sidi Bouzid Ouest", "Souk Jedid", "Essaïda"));
        governorateMap.put("Siliana", List.of("Bargou", "Bou Arada", "Bou Rouis", "El Aroussa", "El Krib", "Er-Rouhia", "Gaâfour", "Kesra", "Makthar", "Siliana Nord", "Siliana Sud"));

        governorateMap.put("Sousse", List.of("Akouda", "Bouficha", "Enfidha", "Hammam Sousse", "Hergla", "Kalâa Kebira", "Kalâa Sghira", "Kondar", "M'saken", "Sidi Bou Ali", "Sidi El Hani", "Soussa Jawhara", "Sousse Medina", "Sousse Riadh", "Sousse Sidi Abdelhamid", "Zaouit – Ksibat Thrayett"));

        governorateMap.put("Tataouine", List.of("Bir Lahmar", "Dhehiba", "Ghomrassen", "Remada", "Smar", "Tataouine Nord", "Tatatouine Sud"));

        governorateMap.put("Tozeur", List.of("Dégach", "Hazoua", "Nefta", "Tamaghza", "Tozeur", "Hammet El Djérid"));

        governorateMap.put("Tunis", List.of("Bab El Bhar", "Bab Souika", "Carthage", "Cité El Khadra", "Djebel Jelloud", "El Kabaria", "El Menzah", "El Omrane", "El Omrane Supérieur", "El Ouardia", "Ettahrir", "Ezzouhour", "Hraïria", "La Goulette", "La Marsa", "Le Bardo", "Le Kram", "Médina", "Sidi El Bechir", "Sidi Hassine", "Sijoumi"));

        governorateMap.put("Zaghouan", List.of("Bir Mchergua", "El Fahs", "En-Nadhour", "Ez-Zriba", "Saouaf", "Zaghouan"));


    }

    @Override
    @Transactional
    public void migrate(Context context) throws Exception {
        String client = userManagementService.getClient();
        if (client.equals("zitouna")) {

            List<OtherGovernorate> governorates = new ArrayList<>();
            List<Delegation> delegations = new ArrayList<>();
            int governorateSortRank = 0;


            this.disableUnneededRegionsAndDelegations();

            for (Map.Entry<String, List<String>> entry : governorateMap.entrySet()) {

                List<String> delegationNames = entry.getValue();

                if (delegationNames.isEmpty()) {
                    continue;
                }
                governorateSortRank++;
                String key = entry.getKey();
                OtherGovernorate governorate = new OtherGovernorate(true, key, governorateSortRank, new ArrayList<>());


                int delegationSortRank = 0;
                for (String delegationIndustryName : delegationNames) {
                    delegationSortRank++;
                    Delegation delegation = new Delegation(true, delegationIndustryName, delegationSortRank);
                    governorate.getDelegations().add(delegation);

                    delegations.add(delegation);

                }


            }

            delegationRepository.saveAll(delegations);
            governorateRepository.saveAll(governorates);


        }
    }

    private void disableUnneededRegionsAndDelegations() {
        List<OtherGovernorate> governoratesToBeDisabled = new ArrayList<>();
        List<Delegation> delegationsToBeDisabled = new ArrayList<>();
        List<OtherGovernorate> activeGovernorates = governorateRepository.findByActive(true);
        activeGovernorates.forEach(governorate -> {
            if (governorateMap.containsKey(governorate.getName())) {
                governorate.getDelegations().forEach(delegation -> {
                    if (delegation.isActive() && governorateMap.get(governorate.getName()).contains(delegation.getName())) {
                        governorateMap.put(governorate.getName(), governorateMap.get(governorate.getName()).stream().filter(d -> !d.equals(delegation.getName())).collect(Collectors.toList()));
                    } else if (!governorateMap.get(governorate.getName()).contains(delegation.getName())) {
                        delegation.setActive(false);
                        delegationsToBeDisabled.add(delegation);
                    }
                });
            } else {
                governorate.setActive(false);
                governoratesToBeDisabled.add(governorate);
            }
        });
        governorateRepository.saveAll(governoratesToBeDisabled);
        delegationRepository.saveAll(delegationsToBeDisabled);
    }
}
