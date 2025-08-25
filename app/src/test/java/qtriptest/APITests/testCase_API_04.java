package qtriptest.APITests;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import org.json.JSONObject;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import java.util.UUID;

public class testCase_API_04 {
    // @BeforeClass(alwaysRun = true)
    // public void init(){
    //     RestAssured.baseURI = "https://content-qtripdynamic-qa-backend.azurewebsites.net";
    //     RestAssured.basePath = "/api/v1/";
    // }

    //@Test(groups = "API")
    @Test(groups = {"API Testing"})
    public void TestCase04(){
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

        Response registerResponse2 = RestAssured.given()
                                                .contentType(ContentType.JSON)
                                                .body(reqBody.toString())
                                                .when()
                                                .post("register");

        Assert.assertEquals(registerResponse2.getStatusCode(), 400,
                            "Registration did not fail, status code= "+registerResponse.getStatusCode()); 
        Assert.assertTrue(registerResponse2.getBody().asString().
                        contains("Email already exists"));
        
    }

}

  

