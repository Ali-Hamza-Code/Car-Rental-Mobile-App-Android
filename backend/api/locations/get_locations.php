<?php
require_once '../../config/database.php';
setHeaders();

if ($_SERVER['REQUEST_METHOD'] !== 'GET') {
    echo json_encode(['success' => false, 'message' => 'Invalid request method']);
    exit;
}

$conn = getConnection();

$sql = "SELECT * FROM locations WHERE is_active = 1 ORDER BY name";
$result = $conn->query($sql);

$locations = [];
while ($row = $result->fetch_assoc()) {
    $locations[] = $row;
}

echo json_encode([
    'success' => true,
    'locations' => $locations
]);

$conn->close();
?>