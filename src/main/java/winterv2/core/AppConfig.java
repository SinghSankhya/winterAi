package winterv2.core;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.Properties;

public class AppConfig {
    private final Properties props;

    private AppConfig(Properties props) {
        this.props = props;
    }

    public static AppConfig load() {
        Properties props = new Properties();

        try(InputStream is = AppConfig.class.getResourceAsStream("/app.properties")) {
            if(is == null) {
                throw new IllegalArgumentException("Properties file cannot be null");
            }
            props.load(new InputStreamReader(is));
        } catch (Exception e) {
            System.out.println("Could not read properties file" + e);
        }
        return new AppConfig(props);
    }

    public Properties getProps() {
        return props;
    }
}
