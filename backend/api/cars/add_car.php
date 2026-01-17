<?php
require_once '../../config/database.php';
setHeaders();

if ($_SERVER['REQUEST_METHOD'] !== 'POST') {
    echo json_encode(['success' => false, 'message' => 'Invalid request method']);
    exit;
}

$data = json_decode(file_get_contents('php://input'), true);

// Validate required fields
$required = ['name', 'type_id', 'brand', 'model', 'year', 'license_plate', 'daily_price'];
foreach ($required as $field) {
    if (empty($data[$field])) {
        echo json_encode(['success' => false, 'message' => "Missing required field: $field"]);
        exit;
    }
}

$conn = getConnection();

// Check if license plate already exists
$stmt = $conn->prepare("SELECT id FROM cars WHERE license_plate = ?");
$stmt->bind_param("s", $data['license_plate']);
$stmt->execute();
if ($stmt->get_result()->num_rows > 0) {
    echo json_encode(['success' => false, 'message' => 'License plate already exists']);
    $stmt->close();
    $conn->close();
    exit;
}
$stmt->close();

$sql = "INSERT INTO cars (name, type_id, brand, model, year, color, license_plate, daily_price, 
        image_url, description, seats, fuel_type, transmission, is_available, is_featured) 
        VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

$stmt = $conn->prepare($sql);

$name = $data['name'];
$typeId = intval($data['type_id']);
$brand = $data['brand'];
$model = $data['model'];
$year = intval($data['year']);
$color = isset($data['color']) ? $data['color'] : 'White';
$licensePlate = $data['license_plate'];
$dailyPrice = floatval($data['daily_price']);
$imageUrl = isset($data['image_url']) ? $data['image_url'] : '';
$description = isset($data['description']) ? $data['description'] : '';
$seats = isset($data['seats']) ? intval($data['seats']) : 5;
$fuelType = isset($data['fuel_type']) ? $data['fuel_type'] : 'petrol';
$transmission = isset($data['transmission']) ? $data['transmission'] : 'automatic';
$isAvailable = isset($data['is_available']) ? intval($data['is_available']) : 1;
$isFeatured = isset($data['is_featured']) ? intval($data['is_featured']) : 0;

$stmt->bind_param(
    "sissisdsssssiii",
    $name,
    $typeId,
    $brand,
    $model,
    $year,
    $color,
    $licensePlate,
    $dailyPrice,
    $imageUrl,
    $description,
    $seats,
    $fuelType,
    $transmission,
    $isAvailable,
    $isFeatured
);

if ($stmt->execute()) {
    $carId = $conn->insert_id;

    // Get the created car
    $stmt2 = $conn->prepare("SELECT c.*, ct.name as type_name FROM cars c LEFT JOIN car_types ct ON c.type_id = ct.id WHERE c.id = ?");
    $stmt2->bind_param("i", $carId);
    $stmt2->execute();
    $car = $stmt2->get_result()->fetch_assoc();
    $stmt2->close();

    echo json_encode([
        'success' => true,
        'message' => 'Car added successfully',
        'car' => $car
    ]);
} else {
    echo json_encode(['success' => false, 'message' => 'Failed to add car: ' . $stmt->error]);
}

$stmt->close();
$conn->close();
?>