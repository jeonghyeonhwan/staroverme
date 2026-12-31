package starsoverme.domain.light.client;

import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import starsoverme.exceptions.BusinessException;
import starsoverme.exceptions.ErrorCode;

import java.io.IOException;
import java.math.BigDecimal;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@ExtendWith(OutputCaptureExtension.class)
class LightPollutionClientTest {

    private static final String API_KEY = "test-api-key";

    private HttpServer server;
    private LightPollutionClient client;

    @BeforeEach
    void setUp() throws IOException {
        server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
        server.start();
        client = new LightPollutionClient(
                "http://localhost:" + server.getAddress().getPort() + "/raster", API_KEY, "layer");
    }

    @AfterEach
    void tearDown() {
        server.stop(0);
    }

    @Test
    @DisplayName("조회 : 숫자 응답을 소수점 셋째 자리까지 반올림한다")
    void getPointValue() {
        respond(200, "12.34567");

        assertThat(client.getPointValue(BigDecimal.ONE, BigDecimal.TEN)).isEqualByComparingTo("12.346");
    }

    @Test
    @DisplayName("조회 : 200 이어도 숫자가 아니면 LIGHT_POLLUTION_API_ERROR 예외")
    void getPointValue_notNumber() {
        respond(200, "Invalid request");

        assertApiError();
    }

    @Test
    @DisplayName("조회 : 에러 응답이면 예외가 나고 로그에 인증키를 남기지 않는다")
    void getPointValue_serverError(CapturedOutput output) {
        // 에러 본문에 요청 주소가 그대로 담겨 오는 경우
        respond(500, "error : /raster?key=" + API_KEY);

        assertApiError();
        assertThat(output).contains("호출 실패").doesNotContain(API_KEY);
    }

    @Test
    @DisplayName("조회 : 연결하지 못하면 예외가 나고 로그에 인증키를 남기지 않는다")
    void getPointValue_connectFail(CapturedOutput output) {
        server.stop(0);

        assertApiError();
        assertThat(output).contains("호출 실패").doesNotContain(API_KEY);
    }

    private void assertApiError() {
        assertThatThrownBy(() -> client.getPointValue(BigDecimal.ONE, BigDecimal.TEN))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.LIGHT_POLLUTION_API_ERROR);
    }

    private void respond(int status, String body) {
        server.createContext("/raster", exchange -> {
            byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(status, bytes.length);
            exchange.getResponseBody().write(bytes);
            exchange.close();
        });
    }
}
