let map;
let marker;

/* ================= INIT MAP ================= */
function initMap() {
    map = L.map("map").setView([20.5937, 78.9629], 5);

    L.tileLayer("https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png", {
        attribution: "© OpenStreetMap"
    }).addTo(map);
}

/* ================= UPDATE MAP ================= */
async function updateMap(city) {

    const geoUrl = `https://nominatim.openstreetmap.org/search?format=json&q=${city}`;
    const response = await fetch(geoUrl);
    const data = await response.json();

    if (!data || data.length === 0) return;

    const lat = data[0].lat;
    const lon = data[0].lon;

    map.setView([lat, lon], 10);

    if (marker) map.removeLayer(marker);

    marker = L.marker([lat, lon])
        .addTo(map)
        .bindPopup(city)
        .openPopup();
}

/* ================= LOAD HISTORY ================= */
async function loadHistory() {

    const response = await fetch("/WeatherApp/weather?action=history");
    const data = await response.json();

    let rows = "";
    data.forEach(r => {
        rows += `
            <tr>
                <td>${r.city}</td>
                <td>${r.temp}</td>
                <td>${r.humidity}</td>
                <td>${r.wind}</td>
                <td>${r.weather}</td>
                <td>${r.time}</td>
            </tr>`;
    });

    document.getElementById("history").innerHTML = rows;
}

/* ================= MAIN WEATHER ================= */
async function getWeather() {

    const city = document.getElementById("city").value.trim();
    if (city === "") {
        alert("Enter city name");
        return;
    }

    const apiKey = "85e4f1828c2e560d93b04db7204f7520";

    const response = await fetch(
        `https://api.openweathermap.org/data/2.5/weather?q=${city}&appid=${apiKey}&units=metric`
    );

    const data = await response.json();
    if (data.cod !== 200) {
        alert("City not found");
        return;
    }

    const temp = data.main.temp;
    const humidity = data.main.humidity;
    const wind = data.wind.speed;
    const weather = data.weather[0].main;

    document.getElementById("output").innerHTML = `
        <p><b>City:</b> ${city}</p>
        <p><b>Temperature:</b> ${temp} °C</p>
        <p><b>Humidity:</b> ${humidity} %</p>
        <p><b>Wind Speed:</b> ${wind} m/s</p>
        <p><b>Condition:</b> ${weather}</p>
    `;

    updateMap(city);

    // Save to DB via servlet
    await fetch(
        `/WeatherApp/weather?city=${encodeURIComponent(city)}&temp=${temp}&humidity=${humidity}&wind=${wind}&weather=${weather}`
    );

    loadHistory();
}

/* ================= INIT ================= */
window.onload = function () {
    initMap();
    loadHistory();
};
