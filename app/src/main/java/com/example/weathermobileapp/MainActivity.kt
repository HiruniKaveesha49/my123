package com.example.weathermobileapp

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar //loading indicator
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import org.json.JSONObject //Convert API response to JASON format
import java.net.HttpURLConnection //sent HTTP request to internet server
import java.net.URL //convert URL address to Kotlin object
import java.net.URLEncoder // put city name safely to the URL
import java.util.concurrent.Executors // create background thread

class MainActivity : AppCompatActivity() { //AppCompatActivity() - parent class

    // Put your NEW OpenWeather API key here
    private val API_KEY = "5aad822d62135fa733504aa7aa9bce8f"

    private lateinit var etCity: EditText //lateinit = later initialize | :EditText - varial type
    private lateinit var btnSearch: Button

    private lateinit var tvCity: TextView
    private lateinit var tvTemperature: TextView
    private lateinit var tvCondition: TextView
    private lateinit var tvHumidity: TextView
    private lateinit var tvWind: TextView

    private lateinit var tvStatus: TextView // view error msg
    private lateinit var progressBar: ProgressBar // view loading animation when execute API request

    private val executor = Executors.newSingleThreadExecutor() // Executors - concurrency(can do multiple works at the same time 1)request API, 2)wait for response 3)process JASON ) utility class| newSingleThreadExecutor() -  create one background worker thread

    //override - parent class method | fun - function | onCreate - open activity | savedInstanceState - the parameter get previous state information to activity | bundle -object as parameter type | ? can be null | super-parent
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // load activity.xml
        setContentView(R.layout.activity_main)
        // find view from xml using Id
        etCity = findViewById(R.id.etCity)
        btnSearch = findViewById(R.id.btnSearch)

        tvCity = findViewById(R.id.tvCity)
        tvTemperature = findViewById(R.id.tvTemperature)
        tvCondition = findViewById(R.id.tvCondition)
        tvHumidity = findViewById(R.id.tvHumidity)
        tvWind = findViewById(R.id.tvWind)

        tvStatus = findViewById(R.id.tvStatus)
        progressBar = findViewById(R.id.progressBar)

        //setOnClickListener - click event listener
        btnSearch.setOnClickListener {

            //etCity - city input EditText
            //.text - get user input as text
            //.toString() - input convert as String
            //.trim() - remove unwanted spaces
            // val city - store input as final city variable
            val city = etCity.text.toString().trim()

            //check empty city
            if (city.isEmpty()) {
                //show Status msg as TextView
                tvStatus.text = "Please enter a city name."
                //clear existing old weather results
                clearWeather()

            } else {

                //call get weather function, use city as parameter
                getWeather(city)
            }
        }
    }

    private fun getWeather(city: String) {

        // visible progressBar
        // before hidden now loading spinner visible
        progressBar.visibility = View.VISIBLE

        // search button temporarily disable
        // if user click repeatedly it send many API requests
        // button is disable till API request is success
        btnSearch.isEnabled = false
        //clear old status error msg
        tvStatus.text = ""

        //exite from main thread and go to background thread
        executor.execute {

            //var - value later change
            //connection - variable name
            //HttpURLConnection - variable type, but can be null | initially - null
            var connection: HttpURLConnection? = null

            try {

                //URLEncoder.encode() - convert city name to URL-safe format
                //UTF-8 - standard of character encoding
                val encodedCity =
                    URLEncoder.encode(city, "UTF-8")

                // complete API URL request
                val urlString =
                    "https://api.openweathermap.org/data/2.5/weather" + // base Url -| /data/2.5/weather- endpoint| Specific API path of server
                            "?q=$encodedCity" + // query parameter | ?-query parameter start | q - city query
                            "&appid=$API_KEY" + // & - next query parameter | appid - API key parameter
                            "&units=metric"

                //convert string to URL object
                //urlString - this is normal text/String
                //URL - this is a class | it convert urlstring to object
                val url = URL(urlString)

                //.openConnection() - create connection from object to server
                //return type is URLConnection
                // as - casting
                connection =
                    url.openConnection() as HttpURLConnection

                connection.requestMethod = "GET"

                //10s wait for pass data what connect -server ekt connection hdgnn yn time eka
                connection.connectTimeout = 10000
                // server response eka enkn wait krn time eka
                connection.readTimeout = 10000
                //begin actual request process
                connection.connect()

                val responseCode =
                    //get HTTP status code from server
                    // 200 - success
                    // 401 - Unauthorized / invalid API key
                    // 404 - Not found
                    // 500 - server error
                    connection.responseCode

                // check responseCode
                if (responseCode == 200) {

                    //server eken ena raw data stream eka gnnw
                    //water pipe ekakin env vge continuously byte env
                    val response =
                        connection.inputStream
                            //
                            .bufferedReader()
                            .use {
                                it.readText()
                            }

                    val jsonObject =
                        JSONObject(response)

                    // CITY
                    val cityName =
                        jsonObject.getString("name")

                    // MAIN OBJECT
                    val mainObject =
                        jsonObject.getJSONObject("main")

                    // TEMPERATURE
                    val temperature =
                        mainObject.getDouble("temp")

                    // HUMIDITY
                    val humidity =
                        mainObject.getInt("humidity")

                    // WEATHER ARRAY
                    val weatherArray =
                        jsonObject.getJSONArray("weather")

                    val weatherObject =
                        weatherArray.getJSONObject(0)

                    // WEATHER CONDITION
                    val condition =
                        weatherObject.getString("description")

                    // WIND OBJECT
                    val windObject =
                        jsonObject.getJSONObject("wind")

                    // OpenWeather metric wind speed = m/s
                    val windSpeedMs =
                        windObject.getDouble("speed")

                    // Convert m/s to km/h
                    val windSpeedKmh =
                        windSpeedMs * 3.6

                    runOnUiThread {

                        progressBar.visibility = View.GONE

                        btnSearch.isEnabled = true

                        tvStatus.text = ""

                        tvCity.text =
                            cityName

                        tvTemperature.text =
                            String.format("%.1f°C", temperature)

                        tvCondition.text =
                            condition

                        tvHumidity.text =
                            "Humidity: $humidity%"

                        tvWind.text =
                            String.format(
                                "Wind Speed: %.1f km/h",
                                windSpeedKmh
                            )
                    }

                } else if (responseCode == 404) {

                    runOnUiThread {

                        progressBar.visibility = View.GONE

                        btnSearch.isEnabled = true

                        clearWeather()

                        tvStatus.text =
                            "City not found. Please enter a valid city."
                    }

                } else if (responseCode == 401) {

                    runOnUiThread {

                        progressBar.visibility = View.GONE

                        btnSearch.isEnabled = true

                        clearWeather()

                        tvStatus.text =
                            "Invalid API key. Please check your API key."
                    }

                } else {

                    runOnUiThread {

                        progressBar.visibility = View.GONE

                        btnSearch.isEnabled = true

                        clearWeather()

                        tvStatus.text =
                            "API error. Please try again."
                    }
                }

            } catch (e: Exception) {

                runOnUiThread {

                    progressBar.visibility = View.GONE

                    btnSearch.isEnabled = true

                    clearWeather()

                    tvStatus.text =
                        "Network error. Please check your internet connection."
                }

            } finally {

                connection?.disconnect()
            }
        }
    }

    private fun clearWeather() {

        tvCity.text = ""
        tvTemperature.text = ""
        tvCondition.text = ""
        tvHumidity.text = ""
        tvWind.text = ""
    }

    override fun onDestroy() {
        super.onDestroy()
        executor.shutdown()
    }
}