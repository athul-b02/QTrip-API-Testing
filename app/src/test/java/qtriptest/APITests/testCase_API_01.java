package qtriptest.APITests;

import qtriptest.DP;
import io.restassured.http.ContentType;
import io.restassured.path.json.JsonPath;
import io.restassured.response.ResponseBody;
import org.json.JSONObject;
import org.testng.Assert;
import org.testng.annotations.*;
import org.testng.asserts.SoftAssert;
import io.restassured.http.Method;
import io.restassured.module.jsv.JsonSchemaValidator;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import io.restassured.RestAssured;
import java.io.File;
import java.io.IOException;
import java.util.UUID;
import com.github.fge.jsonschema.main.JsonValidator;
import static org.hamcrest.Matchers.*;



public class testCase_API_01 {

    // @BeforeClass(alwaysRun = true)
    // public void init(){
    //     RestAssured.baseURI = "https://content-qtripdynamic-qa-backend.azurewebsites.net";
    //     RestAssured.basePath = "/api/v1/";
    // }


    //@Test(dataProvider = "data-provider",dataProviderClass = DP.class, priority = 0)
    //@Test(groups = "API")
    @Test(groups = {"API Testing"})
    public void TestCase01(){

        RestAssured.baseURI = "https://content-qtripdynamic-qa-backend.azurewebsites.net";
        RestAssured.basePath = "/api/v1/";
        //UserInfo userInfo = new UserInfo(email, password);
        UserInfo userInfo = new UserInfo("test@gmail.com", "");
        //creating request body for Register API call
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
                                            // .log().all()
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
        //jsonPath.getString("data.id")
        userInfo.setId(jsonPath.getString("data.id"));
        userInfo.setToken(jsonPath.getString("data.token"));

        // System.out.println("user id-->"+userInfo.getId());
        // System.out.println("token-->"+userInfo.getToken());

    }
}
