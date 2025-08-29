//package FilterValidation;
//
//import static org.testng.Assert.assertEquals;
//import static org.testng.Assert.assertTrue;
//
//import java.io.IOException;
//import java.util.ArrayList;
//import java.util.HashMap;
//import java.util.HashSet;
//import java.util.List;
//import java.util.Map;
//import java.util.Set;
//
//import org.testng.annotations.Test;
//
//import ApiUtil.ApiUtils;
//import ConstantsGeneric.ConstantsGenericData;
//import SRPFiltersValidation.data.ExcelReaderData;
//import io.restassured.path.json.JsonPath;
//import io.restassured.response.Response;
//
//public class SrpFilters {
//
//	@Test
//	public void validateLtCtTyAreSame() throws IOException {
//
//		long cumulativeCount = 0;// To hold total count from all pages
//		long totalPropertiesCount = 0; // Total properties across all pages
//		int duplicatePropertyCount = 0;
//		// String excelPath = "D:\\SRPFilter\\Filters.xlsx"; // Update this path
//
//		Set<Object> matchingIds = new HashSet<>(); // <-- Step 1: Declare here
//		Set<Object> nonMatchingCtIds = new HashSet<>();
//		List<Long> locIdMatches = new ArrayList<Long>();
//		List<Long> nonLocIdMatches = new ArrayList<Long>();
//		Set<Object> nonMatchingCategoryIds = new HashSet<>();
//		Set<Object> nonMatchingOwnerTypeIds = new HashSet<>();
//		Set<Object> invalidPossessionStatusIds = new HashSet<>();
//		Set<Object> missingPossessionIds = new HashSet<>();
//		Set<Object> duplicateIds = new HashSet<>();
//
//		List<Map<String, String>> allQueryParams = ExcelReaderData
//				.extractQueryParamsFromExcel(ConstantsGenericData.excelPath);
//
//		for (Map<String, String> baseQueryParams : allQueryParams) {
//			int pageNum = 1;
//
//			while (true) {
//				System.out.println("Fetching page: " + pageNum);
//
//				Map<String, String> queryParams = new HashMap<>(baseQueryParams);
//				queryParams.put("page", String.valueOf(pageNum));
//
////				Response response = RestAssured.given().baseUri(Roots.Base_Url)
////						.basePath(EndPointsPaths.BasePath_Url).queryParams(queryParams)
////						.header("User-Agent", "PostmanRuntime/7.6.0")
////						.header("Cookie",
////								"SRPSESSIONID=MGVlNWQxYmQtNzNkMy00ZmNmLWFiYTYtNDM2OTM3OTYyNmE4; cityCode=3327; cityCookie=3327; cityNameCookie=Bangalore; cityNameTTvl=Bangalore; cookieDtfirstIntr=20250724; firstInteractionCookie=F; firstLocality=Whitefield; localityCookie=88527; localityNameCookie=Whitefield; projectCategory=B; propCategory=Residential; propertyTypeCookie=Multistorey-Apartment%2CBuilder-Floor-Apartment%2CPenthouse%2CStudio-Apartment; subPropertyType=Multistorey-Apartment%2CBuilder-Floor-Apartment%2CPenthouse%2CStudio-Apartment; subPropertyTypeCookie=10002%2C10003%2C10021%2C10022; uniqUserSearchId=3d549cf256144875b7afa36f4f8eae300ee5d1bd_1753304797026; luxuryCookie=N")
////						.accept(ContentType.JSON).contentType(ContentType.JSON).when().get();
//				Response response = ApiUtils.getSrpResponse(queryParams);
//
//				int statusCode = response.statusCode();
//				System.out.println("Status Code: " + statusCode);
//
//				// Stop if status code is not 200 OK
//				if (statusCode != 200) {
//					System.out.println(
//							"🚫 Received non-200 response code (" + statusCode + "). Stopping at page " + pageNum);
//					break;
//				}
//
//				// System.out.println("Response Body:\n" + response.asString());
//
//				JsonPath jsonPath = new JsonPath(response.asString());
//				List<Map<String, Object>> properties = jsonPath.getList("resultList");
//
//				// Stop if no more results
//				if (properties == null || properties.isEmpty()) {
//					System.out.println("🚫 No more results from API. Stopping at page " + pageNum);
//					break;
//				}
//
//				for (Map<String, Object> prop : properties) {
//					Object ctObj = prop.get("ct");
//					Object idObj = prop.get("id");
//					Object locId = prop.get("lt");
//					Object categoryObj = prop.get("cg");
//					Object ppObj = prop.get("pp");
//					Object possessionStatusObj = prop.get("possStatusD");
//
//					if (ctObj != null) {
//						if (ConstantsGenericData.EXPECTED_CT.equals(ctObj.toString().trim())) {
//							if (matchingIds.contains(idObj)) {
//								System.out.println("Duplicate Property ID: " + idObj + ", ct value: " + ctObj);
//								duplicatePropertyCount++; // ✅ Count duplicates
//							}
//							matchingIds.add(idObj);
//						} else {
//							nonMatchingCtIds.add(idObj);
//							System.out.println("Non-matching Property ID: " + idObj + ", ct value: " + ctObj);
//						}
//					} else {
//						nonMatchingCtIds.add(idObj);
//						System.out.println("Non-matching Property ID: " + idObj + ", ct value: null");
//					}
//
//					if (locId != null) {
//						if (ConstantsGenericData.EXPECTED_LT.equals(locId.toString().trim())) {
//							locIdMatches.add(Long.parseLong(locId.toString()));
//
//						} else {
//							nonLocIdMatches.add(Long.parseLong(locId.toString()));
//
//						}
//					}
//
//					if (categoryObj != null) {
//						if (!ConstantsGenericData.EXPECTED_CATEGORY.equals(categoryObj.toString().trim())) {
//							nonMatchingCategoryIds.add(idObj);
//							System.out.println(
//									"❌ Mismatched category for Property ID: " + idObj + ", category: " + categoryObj);
//						}
//					} else {
//						nonMatchingCategoryIds.add(idObj);
//						System.out.println("⚠️ Missing category for Property ID: " + idObj);
//					}
//
//					if (ppObj != null) {
//						if (!ConstantsGenericData.EXPECTED_OWNER_TYPE.equalsIgnoreCase(ppObj.toString().trim())) {
//							nonMatchingOwnerTypeIds.add(idObj);
//							System.out.println(
//									"❌ Mismatched ownerType for Property ID: " + idObj + ", ownerType: " + ppObj);
//						}
//					} else {
//						nonMatchingOwnerTypeIds.add(idObj);
//						System.out.println("⚠️ Missing ownerType for Property ID: " + idObj);
//					}
//
//
//					if (possessionStatusObj != null) {
//						String status = possessionStatusObj.toString().trim();
//						boolean isValid = ConstantsGenericData.VALID_POSSESSION_STATUSES.stream()
//								.anyMatch(valid -> valid.equalsIgnoreCase(status));
//						if (!isValid) {
//							invalidPossessionStatusIds.add(idObj);
//							System.out
//									.println("❌ Invalid possession status for Property ID: " + idObj + " → " + status);
//						}
//					} else {
//						missingPossessionIds.add(idObj);
//						System.out.println("⚠️ Missing possession status for Property ID: " + idObj);
//					}
//
//				}
//
//				totalPropertiesCount += properties.size();
//
//				long count = properties.stream().filter(prop -> {
//					Object ctObj = prop.get("ct");
//					Object ltObj = prop.get("lt");
//
//					if (ctObj == null || ltObj == null)
//						return false;
//
//					String ctStr = ctObj.toString().trim();
//
//					int ltVal;
//					try {
//						ltVal = (ltObj instanceof Number) ? ((Number) ltObj).intValue()
//								: Integer.parseInt(ltObj.toString().trim());
//					} catch (Exception e) {
//						return false;
//					}
//
//					boolean matches = ConstantsGenericData.EXPECTED_CT.equals(ctStr) && ltVal == 88527;
//
////		        if (matches) {
////		            System.out.println("Matching ID: " + prop.get("id"));
////		        }
//
//					return matches;
//				}).count();
//
//				System.out.println("✅ Page " + pageNum + " → Total properties with ct=3327 and lt=88527: " + count);
//
//				cumulativeCount += count;
//
//				pageNum++; // increment to next page
//			}
//
//			System.out.println("==================================Over ALL Suumary===================================");
//			System.out.println("Total unique IDs with ct=3327: " + matchingIds.size());
//			System.out.println("\n🎯 Cumulative total properties with ct=3327 and lt=88527 from pages 1 to Last: "
//					+ cumulativeCount);
//
//			System.out.println("📊 Total properties retrieved from pages 1 to Last (all): " + totalPropertiesCount);
//
//			System.out.println("\n❌ Total properties with non-matching ct values: " + nonMatchingCtIds.size());
//			System.out.println("locId matches : " + locIdMatches.size());
//			System.out.println("locId non matches : " + nonLocIdMatches.size());
//			System.out.println("Property Id's  non matches the ownertype as per provided data set: "
//					+ nonMatchingOwnerTypeIds.size());
//			System.out.println("🔁 Total duplicate property IDs with ct=3327: " + duplicatePropertyCount);
//
////After all pages are processed, print all unmatched IDs in summary
//			if (!nonMatchingCtIds.isEmpty()) {
//				System.out.println("\nSummary of unmatched property IDs:");
//				for (Object id : nonMatchingCtIds) {
//					System.out.println(" - Property ID: " + id);
//				}
//			} else {
//				System.out.println("✅ All properties have ct = 3327, no unmatched ct found.");
//			}
//
//			System.out.println(
//					"❌ Total properties with non-matching or missing category: " + nonMatchingCategoryIds.size());
//			for (Object id : nonMatchingCategoryIds) {
//				System.out.println(" - Property ID with wrong/missing category: " + id);
//			}
//
//			// Assertions
//			assertTrue(nonMatchingCtIds.isEmpty(), "❌ Found properties with wrong/missing ct");
//			assertTrue(nonMatchingCategoryIds.isEmpty(), "❌ Found properties with wrong/missing category");
//			assertTrue(nonMatchingOwnerTypeIds.isEmpty(), "❌ Found properties with wrong/missing owner type");
////						assertTrue(invalidPossessionStatusIds.isEmpty(), "❌ Found properties with invalid possession status");
////						assertTrue(missingPossessionIds.isEmpty(), "⚠️ Missing possession status on some properties");
//			assertEquals(duplicateIds.size(), 0, "❌ Duplicate property IDs found");
//
//		}
//
//	}
//}
