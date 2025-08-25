package qtriptest.APITests;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.module.jsv.JsonSchemaValidator;
import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;
import io.restassured.response.ValidatableResponse;
import io.restassured.specification.RequestSpecification;
import org.json.JSONObject;
import org.openqa.selenium.json.Json;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;
import static org.hamcrest.Matchers.*;

import java.io.File;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.UUID;

public class testCase_API_03 {

    // @BeforeClass(alwaysRun = true)
    // public void init(){
    //     RestAssured.baseURI = "https://content-qtripdynamic-qa-backend.azurewebsites.net";
    //     RestAssured.basePath = "/api/v1/";
    // }

    //@Test(groups = "API")
    @Test(groups = {"API Testing"})
    public void TestCase03(){
        RestAssured.baseURI = "https://content-qtripdynamic-qa-backend.azurewebsites.net";
        RestAssured.basePath = "/api/v1/";

        UserInfo userInfo = new UserInfo("test@gmail.com", "");

        JSONObject reqBody = new JSONObject();
        reqBody.put("email", userInfo.getEmail());
        reqBody.put("password", userInfo.getPassword());
        reqBody.put("confirmpassword", userInfo.getConfirmpassword());

        Response registerResponse = RestAssured.given()
                                                .contentType(ContentType.JSON)
                                                .body(reqBody.toString())
                                                .when()
                                                .post("register");

        
        Assert.assertEquals(registerResponse.getStatusCode(), 201,
                            "Register failed, status code= "+registerResponse.getStatusCode()); 
        
        //creating request for Login API call
        JSONObject loginBody = new JSONObject();
        loginBody.put("email", userInfo.getEmail());
        loginBody.put("password", userInfo.getPassword());

        Response loginResponse = RestAssured.given()
                                        //    .log().all()
                                            .contentType(ContentType.JSON)
                                            .body(loginBody.toString())
                                            .when()
                                            .post("login");
        
                                
        Assert.assertEquals(loginResponse.getStatusCode(), 201,
                            "Login failed, status code= "+registerResponse.getStatusCode()); 
        
        
        File file = new File("src/test/java/qtriptest/APITests/schema.json");

        JsonSchemaValidator matcher = JsonSchemaValidator.matchesJsonSchema(file);
        loginResponse.then().body(matcher)
                            .body("success",equalTo(true))
                            .body("data.token",notNullValue())
                            .body("data.id",notNullValue())
                            .body("data.token",not(emptyOrNullString()))
                            .body("data.id",not(emptyOrNullString()));
        
        JsonPath jsonPath = new JsonPath(loginResponse.getBody().asString());
       
        userInfo.setId(jsonPath.getString("data.id"));
        userInfo.setToken(jsonPath.getString("data.token"));


        Response cityResponse = RestAssured.given()
                                    .queryParam("city", "bengaluru")
                                    .get("adventures");
        Assert.assertEquals(cityResponse.getStatusCode(), 200,
                        "city query failed, status code= "+cityResponse.getStatusCode()); 
        
        
        JsonPath jsonPath1 = new JsonPath(cityResponse.getBody().asString());
        String cityName = jsonPath1.getList("name").get(0).toString();
        String cityId = jsonPath1.getList("id").get(0).toString();

        
        

        JSONObject resBody = new JSONObject();

        resBody.put("userId",userInfo.getId());
        resBody.put("name","testUser");
        resBody.put("date","09-09-2026");
        resBody.put("person","1");
        resBody.put("adventure",cityId);

        
        Response reservationPost =  RestAssured.given()
                                        // .log().all()
                                        .header("Authorization","Bearer "+userInfo.getToken())
                                        .contentType(ContentType.JSON)
                                        .body(resBody.toString())
                                        .when()
                                        .post("reservations/new");
                                        // .then()
                                        // .log().all()
                                        // .extract().response();
        
        Assert.assertEquals(reservationPost.getStatusCode(), 200,
                            "Rservation Post failed, status code = "
                            +reservationPost.getStatusCode());
        
        //validate Reservation
        Response reservationsQuery = RestAssured.given()
                                    .header("Authorization","Bearer "+userInfo.getToken())
                                    .queryParam("id",userInfo.getId())
                                    .when()
                                    .get("reservations");
        reservationsQuery.then().statusCode(200);
        // System.out.println(reservationsQuery.getBody().asPrettyString());

        JsonPath jsonPath3 = new JsonPath(reservationsQuery.getBody().asString());
        List<HashMap<String,String>> res = jsonPath3.get("$");

        boolean flag = false;

        for(HashMap<String,String>map: res){
            //System.out.println(map.get("userId"));
            if(map.get("userId").equals(userInfo.getId())
                //&&map.get("name").equals("TestUser")
                &&map.get("date").equals("09-09-2026")
                &&map.get("person").equals("1")
                &&map.get("adventure").equals(cityId)
                ){
                    flag = true;
                }
        Assert.assertTrue(flag,"Reservation not found");
                
        }
    }

}
