package qtriptest.APITests;

import qtriptest.DP;
import io.restassured.http.ContentType;
import io.restassured.module.jsv.JsonSchemaValidator;
import io.restassured.path.json.JsonPath;
import io.restassured.response.ResponseBody;
import org.json.JSONObject;
import org.testng.Assert;
import org.testng.annotations.*;
import org.testng.asserts.SoftAssert;
import io.restassured.http.Method;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import io.restassured.RestAssured;
import static org.hamcrest.Matchers.*;

import java.io.File;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.UUID;
public class testCase_API_02 {
    // @BeforeClass(alwaysRun = true)
    // public void init(){
    //     RestAssured.baseURI = "https://content-qtripdynamic-qa-backend.azurewebsites.net";
    //     RestAssured.basePath = "/api/v1/";
    // }

    //@Test(groups = "API")
    @Test(groups = {"API Testing"})
    public void TestCase02(){
        RestAssured.baseURI = "https://content-qtripdynamic-qa-backend.azurewebsites.net";
        RestAssured.basePath = "/api/v1/";

        //creating request body for Register API call
        // JSONObject responseBody = new JSONObject();
        // responseBody.put("email", userInfo.getEmail());
        // responseBody.put("password", userInfo.getPassword());
        // responseBody.put("confirmpassword", userInfo.getConfirmpassword());

        Response cityQueryReponse = RestAssured.given()
                                                .contentType(ContentType.JSON)
                                                .queryParam("q", "beng")
                                                .when()
                                                .get("cities");

        
        Assert.assertEquals(cityQueryReponse.getStatusCode(), 200,
                            "city query failed, status code= "+cityQueryReponse.getStatusCode()); 
        
        
        
        File file = new File("src/test/java/qtriptest/APITests/schema_cityQuery.json");

        JsonSchemaValidator matcher = JsonSchemaValidator.matchesJsonSchema(file);
        
        cityQueryReponse.then()
                        .body(matcher);
        
        JsonPath jsonPath = new JsonPath(cityQueryReponse.getBody().asString());
        List<HashMap<String,String>> cities = jsonPath.get("$");
        //jsonPath.getString("data.id")

        Assert.assertEquals(cities.size(), 1,
            "Array length for city query response is not equal to 1 and is "+ cities.size());
        Assert.assertTrue(cities.get(0).get("description").contains("100+ Places"),
                        "Description does not contain 100+ places");
        
        

    }



}
