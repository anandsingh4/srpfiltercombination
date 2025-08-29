package PropertyValidator;

import java.util.*;
import ConstantsGeneric.ConstantsGenericData;

public class PropertyValidator {
	public Set<Object> matchingIds = new HashSet<>();
	public int duplicatePropertyCount = 0;
	public Set<Object> duplicateIds = new HashSet<>();

	public Set<Object> nonMatchingCtIds = new HashSet<>();
	public Set<Long> locIdMatches = new HashSet<>();
	public Set<Long> nonLocIdMatches = new HashSet<>();

	public Set<Object> nonMatchingCategoryIds = new HashSet<>();
	public Set<Object> nonMatchingOwnerTypeIds = new HashSet<>();

	public Set<Object> invalidPossessionStatusIds = new HashSet<>();
	public Set<Object> missingPossessionIds = new HashSet<>();
	
	public Set<Long> acIdMatches = new HashSet<>();
	public Set<Long> nonAcIdMatches = new HashSet<>();
	
	public Set<Object> propertyTypeMatch = new HashSet<>();
	public Set<Object> propertyTypeNonMatch = new HashSet<>();
	
	public Set<Object> FurnishingStatusMatch = new HashSet<>();
	public Set<Object> FurnishingStatusNonMatch = new HashSet<>();
	
	public Set<Object> BedroomStatusMatch = new HashSet<>();
	public Set<Object> BedroomStatusNonMatch = new HashSet<>();


	public void validateProperty(Map<String, Object> prop, Map<String, Object> expectedValues) {
		Object idObj = prop.get("id");

		String expectedCt = (String) expectedValues.get("expected_ct");
		String expectedLt = (String) expectedValues.get("expected_lt");
		String expectedCg = (String) expectedValues.get("expected_cg");
		String expectedPp = (String) expectedValues.get("expected_pp");
		String expectedAc = (String) expectedValues.get("expected_ac");
		String expectedpropertyType = (String) expectedValues.get("expected_propertyType");
		String expectedFurnishingStatus=(String) expectedValues.get("expected_furnished");
		String expectedbedroom=(String) expectedValues.get("expected_bedrooms");
		
	//	if (expectedCt != null && !expectedCt.trim().isEmpty()) {
		Object ctObj = prop.get("ct");
		if (ctObj != null && ctObj.toString().trim().equalsIgnoreCase(expectedCt)) {
			if (!matchingIds.add(idObj)) {
				duplicatePropertyCount++;
				duplicateIds.add(idObj);
			}
		} else {
			nonMatchingCtIds.add(idObj);
		}
		//}

		Object ltObj = prop.get("lt");
		if (ltObj != null && ltObj.toString().trim().equals(expectedLt)) {
			locIdMatches.add(Long.parseLong(ltObj.toString()));
		} else if (ltObj != null) {
			nonLocIdMatches.add(Long.parseLong(ltObj.toString()));
		}

		Object cgObj = prop.get("cg");
		if (cgObj == null || !cgObj.toString().trim().equalsIgnoreCase(expectedCg)) {
			nonMatchingCategoryIds.add(idObj);
		}

		Object ppObj = prop.get("pp");
		if (ppObj == null || !ppObj.toString().trim().equalsIgnoreCase(expectedPp)) {
			nonMatchingOwnerTypeIds.add(idObj);
		}
		
//		Object acObj = prop.get("ac");
//		if (acObj != null && acObj.toString().trim().equalsIgnoreCase(expectedAc)) {
//		    acIdMatches.add(Long.parseLong(acObj.toString()));
//		} else if (acObj != null) {
//		    nonAcIdMatches.add(Long.parseLong(acObj.toString()));
//		}
		
		if (expectedAc != null && !expectedAc.trim().isEmpty()) {
		    Object acObj = prop.get("ac");
		    if (acObj != null && acObj.toString().trim().equalsIgnoreCase(expectedAc)) {
		        acIdMatches.add(Long.parseLong(acObj.toString()));
		    } else if (acObj != null) {
		        nonAcIdMatches.add(Long.parseLong(acObj.toString()));
		    }
		}
		
		
		Object propertyTypeObj = prop.get("propertyType");
	    if (propertyTypeObj != null && propertyTypeObj.toString().trim().equals(expectedpropertyType)) {
	    	propertyTypeMatch.add(Long.parseLong(propertyTypeObj.toString()));
	    } else if (propertyTypeObj != null) {
	    	propertyTypeNonMatch.add(Long.parseLong(propertyTypeObj.toString()));
	    }
		
	    
//	    Object furnishingStatusObj = prop.get("furnishedD");
//	    if (furnishingStatusObj != null && furnishingStatusObj.toString().trim().equals(expectedFurnishingStatus)) {
//	    	FurnishingStatusMatch.add(furnishingStatusObj.toString());
//	    } else if (furnishingStatusObj != null) {
//	    	FurnishingStatusNonMatch.add(furnishingStatusObj.toString());
//	    }
	    
	    
	 // Mapping numeric Excel furnishing codes to API response text
	    Map<String, String> furnishingMap = new HashMap<>();
	    furnishingMap.put("11900", "Furnished");
	    furnishingMap.put("11901", "Semi-Furnished");
	    furnishingMap.put("11902", "Unfurnished");

	    // Convert expected code from Excel to expected API label
	    String expectedFurnishingLabel = furnishingMap.get(expectedFurnishingStatus);

	    // Now validate against API response
	    Object furnishingStatusObj = prop.get("furnishedD");
	    if (furnishingStatusObj != null && furnishingStatusObj.toString().trim().equalsIgnoreCase(expectedFurnishingLabel)) {
	        FurnishingStatusMatch.add(furnishingStatusObj.toString().trim());
	    } else if (furnishingStatusObj != null) {
	        FurnishingStatusNonMatch.add(furnishingStatusObj.toString().trim());
	        //System.out.println("Mismatch furnishing status is:" +FurnishingStatusNonMatch);
	    }
	    
	    
	    Object bedroomTypeObj = prop.get("bd");
	    if (bedroomTypeObj != null && bedroomTypeObj.toString().trim().equals(expectedbedroom)) {
	    	BedroomStatusMatch.add(Long.parseLong(bedroomTypeObj.toString()));
	    } else if (bedroomTypeObj != null) {
	    	BedroomStatusNonMatch.add(Long.parseLong(bedroomTypeObj.toString()));
	    	System.out.println("Mismatch → Expected: " + expectedbedroom + ", Actual: " + bedroomTypeObj);
	    }

	 

		Object possessionStatusObj = prop.get("possStatusD");
		if (possessionStatusObj != null) {
			String status = possessionStatusObj.toString().trim();
			boolean isValid = ConstantsGenericData.VALID_POSSESSION_STATUSES.stream()
					.anyMatch(valid -> valid.equalsIgnoreCase(status));
			if (!isValid) {
				invalidPossessionStatusIds.add(idObj);
			}
		} else {
			missingPossessionIds.add(idObj);
		}
	}
	
	public long countMatchingCtLt(List<Map<String, Object>> properties,String expectedCt,String expectedLt) {
        return properties.stream().filter(prop -> {
            Object ctObj = prop.get("ct");
            Object ltObj = prop.get("lt");
            if (ctObj == null || ltObj == null) return false;
            return expectedCt.equals(ctObj.toString().trim())
                && expectedLt.equals(ltObj.toString().trim());
        }).count();
    }
}

	    
	


