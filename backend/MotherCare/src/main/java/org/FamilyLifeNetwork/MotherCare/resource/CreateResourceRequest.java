package org.FamilyLifeNetwork.MotherCare.resource;

import java.util.List;

public record CreateResourceRequest(
        String name,
        List<category> category,
        List<counties> countiesServed,
        String address,
        String phoneNumber,
        String website,
        String prerequisites,
        List<String> hours,
        String notes
) {}
