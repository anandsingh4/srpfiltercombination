package FilterValidationTest;

import static org.testng.Assert.*;
import java.io.IOException;
import java.util.*;

import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;

import ApiUtil.ApiUtils;
import ConstantsGeneric.ConstantsGenericData;
import PropertyValidator.PropertyValidator;
import SRPFiltersValidation.data.ExcelReaderData;
import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;

public class SrpFilters {

	@Test
	public void validateLtCtTyAreSame() throws IOException {
		long cumulativeCount = 0;
		long totalPropertiesCount = 0;
		SoftAssert softAssert = new SoftAssert();

		List<Map<String, Object>> allQueryParams = ExcelReaderData
				.extractQueryParamsWithExpectedValues(ConstantsGenericData.excelPath);

		for (Map<String, Object> baseQueryParams : allQueryParams) {
			int pageNum = 1;
			PropertyValidator validator = new PropertyValidator();

			while (pageNum <= 10) {
				System.out.println("Fetching page: " + pageNum);

				Map<String, String> queryParam = new HashMap<>(
						(Map<String, String>) baseQueryParams.get("queryParams"));
				queryParam.put("page", String.valueOf(pageNum));
				Response response = ApiUtils.getSrpResponse(queryParam);
				if (response.statusCode() != 200) {
					System.out.println("🚫 Non-200 response code: " + response.statusCode());
					break;
				}

				JsonPath jsonPath = response.jsonPath();
				List<Map<String, Object>> properties = jsonPath.getList("resultList");

				if (properties == null || properties.isEmpty()) {
					System.out.println("🚫 No results on page " + pageNum);
					break;
				}

				for (Map<String, Object> prop : properties) {
					validator.validateProperty(prop, baseQueryParams);
				}
				String expectedCt = (String) baseQueryParams.get("expected_ct");
				String expectedLt = (String) baseQueryParams.get("expected_lt");

				cumulativeCount += validator.countMatchingCtLt(properties, expectedCt, expectedLt);
				totalPropertiesCount += properties.size();
				pageNum++;
			}

			// Summary
			System.out.println("\n========== ✅ SUMMARY ✅ ==========");
			System.out.println("🎯 Cumulative ct/lt matched: " + cumulativeCount);
			System.out.println("📦 Total properties: " + totalPropertiesCount);
			System.out.println("🔁 Duplicates: " + validator.duplicateIds.size());
			System.out.println("❌ CT mismatches: " + validator.nonMatchingCtIds.size());
			System.out.println("❌ Category mismatches: " + validator.nonMatchingCategoryIds.size());
			System.out.println("❌ OwnerType mismatches: " + validator.nonMatchingOwnerTypeIds.size());
			System.out.println("❌ Invalid possession statuses: " + validator.invalidPossessionStatusIds.size());
			System.out.println("⚠️ Missing possession statuses: " + validator.missingPossessionIds.size());
			//System.out.println("Missing PropertyType:" +validator.propertyTypeMatch);
			//System.out.println("Furnishing statuses: " + validator.FurnishingStatusNonMatch.size());
			
			

			// Assertions
			assertTrue(validator.nonMatchingCtIds.isEmpty(), "❌ Mismatched ct values");
			assertTrue(validator.nonMatchingCategoryIds.isEmpty(), "❌ Mismatched category values");
			assertTrue(validator.nonMatchingOwnerTypeIds.isEmpty(), "❌ Mismatched owner type");
			assertTrue(validator.nonAcIdMatches.isEmpty(), "❌ Mismatched ac type");
			//validator.propertyTypeNonMatch.add(999); // Dummy mismatched value
			assertTrue(validator.propertyTypeNonMatch.isEmpty(), "❌ Mismatched PropertyType");
			//assertFalse(validator.propertyTypeNonMatch.isEmpty(), "Forcing failure — propertyTypeNonMatch should not be empty");
			//assertTrue(validator.FurnishingStatusNonMatch.isEmpty(), "❌ Mismatched FurnishingStatus");
			
			softAssert.assertTrue(
				    validator.FurnishingStatusNonMatch.isEmpty(),
				    "❌ Mismatched FurnishingStatus → Found: " + validator.FurnishingStatusNonMatch
				);
			
			//validator.BedroomStatusNonMatch.add(999); // Dummy mismatched value
			assertTrue(validator.BedroomStatusNonMatch.isEmpty(), "❌ Mismatched bedroom type");
//			softAssert.assertTrue(
//				    validator.BedroomStatusNonMatch.isEmpty(),
//				    "❌ Mismatched bedroom type → Found: " + validator.BedroomStatusNonMatch
//				);

			

			
			
			//assertTrue(validator.nonLocIdMatches.isEmpty(), "❌ Mismatched locality list");
			
//			if (!validator.nonLocIdMatches.isEmpty()) {
//			    softAssert.fail("❌ Mismatched locality list for property IDs: " + validator.nonLocIdMatches);
//			}


            softAssert.assertTrue(validator.invalidPossessionStatusIds.isEmpty(),
                    "❌ Invalid possession statuses found: " + validator.invalidPossessionStatusIds);

            softAssert.assertTrue(validator.missingPossessionIds.isEmpty(),
                    "⚠️ Missing possession statuses: " + validator.missingPossessionIds);

//			if (!validator.invalidPossessionStatusIds.isEmpty()) {
//				System.out.println("❌ Invalid Possession Status Property IDs: " + validator.invalidPossessionStatusIds);
//				softAssert.fail("❌ Invalid possession status found for IDs: " + validator.invalidPossessionStatusIds);
//			}
//
//			// Missing possession statuses
//			if (!validator.missingPossessionIds.isEmpty()) {
//				System.out.println("⚠️ Missing Possession Status Property IDs: " + validator.missingPossessionIds);
//				softAssert.fail("⚠️ Possession status missing for IDs: " + validator.missingPossessionIds);
//			}
		}

		softAssert.assertAll();
	}
}
