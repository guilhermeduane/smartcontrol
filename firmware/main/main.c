#include <stdio.h>
#include <string.h>
#include "freertos/FreeRTOS.h"
#include "freertos/task.h"
#include "esp_system.h"
#include "esp_wifi.h"
#include "esp_event.h"
#include "esp_log.h"
#include "nvs_flash.h"
#include "driver/gpio.h"
#include "mqtt_client.h"
#include "secrets.h"

static const char *TAG = "SMART_CONTROL";
#define LED_GPIO 2

static void mqtt_event_handler(void *handler_args, esp_event_base_t base,
int32_t event_id, void *event_data) {
    esp_mqtt_event_handle_t event = event_data;
    
    switch ((esp_mqtt_event_id_t)event_id) {
    case MQTT_EVENT_CONNECTED:
        ESP_LOGI(TAG, "MQTT Connected! assign topic...");
        esp_mqtt_client_subscribe(event->client,
        "devices/esp32-01/command", 0);
        break;
        
    case MQTT_EVENT_DATA:
        ESP_LOGI(TAG, "msg received on topic: %.*s",
event->topic_len, event->topic);
        
        if (strncmp(event->data, "ON", event->data_len) == 0) {
            gpio_set_level(LED_GPIO, 1);
            ESP_LOGI(TAG, "LED -> ON");
        } else if (strncmp(event->data, "OFF", event->data_len) == 0) {
            gpio_set_level(LED_GPIO, 0);
            ESP_LOGI(TAG, "LED -> OFF");
        }
        break;
        
    case MQTT_EVENT_ERROR:
        ESP_LOGI(TAG, "MQTT connection error");
        break;
    default:
        break;
    }
}

static void wifi_init_sta(void) {
    esp_netif_init();
    esp_event_loop_create_default();
    esp_netif_create_default_wifi_sta();
    wifi_init_config_t cfg = WIFI_INIT_CONFIG_DEFAULT();
    esp_wifi_init(&cfg);

    wifi_config_t wifi_config = {
        .sta = {
            .ssid = WIFI_SSID,
            .password = WIFI_PASS,
            .threshold.authmode = WIFI_AUTH_WPA2_PSK,
        },
    };
    esp_wifi_set_mode(WIFI_MODE_STA);
    esp_wifi_set_config(WIFI_IF_STA, &wifi_config);
    esp_wifi_start();
    
    ESP_LOGI(TAG, "Connecting WiFi...");
    esp_wifi_connect();
}

void app_main(void) {
    esp_err_t ret = nvs_flash_init();
    if (ret == ESP_ERR_NVS_NO_FREE_PAGES || ret == 
ESP_ERR_NVS_NEW_VERSION_FOUND) {
      ESP_ERROR_CHECK(nvs_flash_erase());
      ret = nvs_flash_init();
    }
    ESP_ERROR_CHECK(ret);

    gpio_reset_pin(LED_GPIO);
    gpio_set_direction(LED_GPIO, GPIO_MODE_OUTPUT);

    wifi_init_sta();
    
    vTaskDelay(5000 / portTICK_PERIOD_MS);

    const esp_mqtt_client_config_t mqtt_cfg = {
        .broker.address.uri = BROKER_URI,
        .credentials.username = BROKER_USER,
        .credentials.authentication.password = BROKER_PASS,
    };

    esp_mqtt_client_handle_t client = esp_mqtt_client_init(&mqtt_cfg);
    esp_mqtt_client_register_event(client, ESP_EVENT_ANY_ID, 
mqtt_event_handler, NULL);
    esp_mqtt_client_start(client);
}
