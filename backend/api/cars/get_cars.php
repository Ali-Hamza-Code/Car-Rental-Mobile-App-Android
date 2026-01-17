<?php
require_once '../../config/database.php';
setHeaders();

if ($_SERVER['REQUEST_METHOD'] !== 'GET') {
    echo json_encode(['success' => false, 'message' => 'Invalid request method']);
    exit;
}

$conn = getConnection();

$typeId = isset($_GET['type_id']) ? intval($_GET['type_id']) : null;
$availableOnly = isset($_GET['available']) ? $_GET['available'] === 'true' : true;
$featured = isset($_GET['featured']) ? $_GET['featured'] === 'true' : false;

$sql = "SELECT c.*, ct.name as type_name FROM cars c 
        LEFT JOIN car_types ct ON c.type_id = ct.id 
        WHERE 1=1";

$params = [];
$types = "";

if ($typeId) {
    $sql .= " AND c.type_id = ?";
    $params[] = $typeId;
    $types .= "i";
}

if ($availableOnly) {
    $sql .= " AND c.is_available = 1";
}

if ($featured) {
    $sql .= " AND c.is_featured = 1";
}

$sql .= " ORDER BY c.is_featured DESC, c.created_at DESC";

$stmt = $conn->prepare($sql);

if (!empty($params)) {
    $stmt->bind_param($types, ...$params);
}

$stmt->execute();
$result = $stmt->get_result();

$cars = [];
while ($row = $result->fetch_assoc()) {
    $cars[] = $row;
}

echo json_encode([
    'success' => true,
    'cars' => $cars
]);

$stmt->close();
$conn->close();
?>