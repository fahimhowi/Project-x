extends Node3D

var rng := RandomNumberGenerator.new()
var ground_material: StandardMaterial3D
var road_material: StandardMaterial3D
var building_material: StandardMaterial3D

const TREE_SCENE := preload("res://assets/models/tree_small_02/tree_small_02.gltf")
const TREE_TARGET := 65
var terrain_noise := FastNoiseLite.new()

func _ready():
    rng.seed = 20261209
    create_environment()
    create_ground()
    create_roads()
    create_city()
    create_village()
    create_trees()
    create_player()
    create_day_night()

func create_environment():
    var world_env := WorldEnvironment.new()
    var env := Environment.new()

    env.background_mode = Environment.BG_SKY

    var sky := Sky.new()
    var sky_material := ProceduralSkyMaterial.new()

    sky_material.sky_top_color = Color(0.12, 0.3, 0.58)
    sky_material.sky_horizon_color = Color(0.65, 0.78, 0.9)
    sky_material.ground_bottom_color = Color(0.18, 0.2, 0.16)
    sky_material.ground_horizon_color = Color(0.55, 0.62, 0.55)

    sky.sky_material = sky_material
    env.sky = sky
    env.ambient_light_source = Environment.AMBIENT_SOURCE_SKY
    env.ambient_light_energy = 0.65
    env.tonemap_mode = Environment.TONE_MAPPER_FILMIC

    world_env.environment = env
    add_child(world_env)

    var sun := DirectionalLight3D.new()
    sun.name = "Sun"
    sun.rotation_degrees = Vector3(-48, -30, 0)
    sun.light_energy = 1.2
    sun.shadow_enabled = true
    add_child(sun)

func terrain_height(x: float, z: float) -> float:
    # Keep roads, city, village and player area flat.
    if abs(x) < 6.0 or abs(z) < 6.0:
        return 0.0

    if x > -42 and x < 5 and z > -32 and z < 8:
        return 0.0

    if x > 21 and x < 72 and z > -34 and z < 17:
        return 0.0

    var distance_from_center := Vector2(x, z).length()
    var hill_factor: float = clampf((distance_from_center - 48.0) / 35.0, 0.0, 1.0)

    var small_hills := terrain_noise.get_noise_2d(x, z) * 2.4
    var large_hills := terrain_noise.get_noise_2d(x * 0.35, z * 0.35) * 5.0

    return (small_hills + large_hills) * hill_factor


func create_ground():
    terrain_noise.seed = 20261210
    terrain_noise.noise_type = FastNoiseLite.TYPE_SIMPLEX
    terrain_noise.frequency = 0.025
    terrain_noise.fractal_octaves = 4
    terrain_noise.fractal_gain = 0.5

    var surface := SurfaceTool.new()
    surface.begin(Mesh.PRIMITIVE_TRIANGLES)

    var segments := 90
    var step := 2.0
    var half_size := 90.0

    for z in range(segments):
        for x in range(segments):
            var x0 := -half_size + x * step
            var x1 := x0 + step
            var z0 := -half_size + z * step
            var z1 := z0 + step

            var p00 := Vector3(x0, terrain_height(x0, z0), z0)
            var p10 := Vector3(x1, terrain_height(x1, z0), z0)
            var p01 := Vector3(x0, terrain_height(x0, z1), z1)
            var p11 := Vector3(x1, terrain_height(x1, z1), z1)

            surface.add_vertex(p00)
            surface.add_vertex(p01)
            surface.add_vertex(p10)

            surface.add_vertex(p10)
            surface.add_vertex(p01)
            surface.add_vertex(p11)

    surface.generate_normals()

    var terrain_mesh := surface.commit()
    var terrain := MeshInstance3D.new()
    terrain.name = "RealisticTerrain"
    terrain.mesh = terrain_mesh

    var material := StandardMaterial3D.new()
    material.albedo_color = Color(0.30, 0.39, 0.24)
    material.roughness = 1.0
    terrain.material_override = material

    add_child(terrain)
    terrain.create_trimesh_collision()

func create_roads():
    road_material = StandardMaterial3D.new()
    road_material.albedo_color = Color(0.16, 0.16, 0.17)

    make_road(Vector3(0, 0.03, 0), Vector3(8, 0.12, 180))
    make_road(Vector3(0, 0.04, 0), Vector3(180, 0.12, 8))

func make_road(pos: Vector3, dimensions: Vector3):
    var road := MeshInstance3D.new()
    var mesh := BoxMesh.new()
    mesh.size = dimensions
    road.mesh = mesh
    road.position = pos
    road.material_override = road_material
    add_child(road)

func create_city():
    building_material = StandardMaterial3D.new()
    building_material.albedo_color = Color(0.55, 0.58, 0.62)

    for x in range(-34, -3, 10):
        for z in range(-25, 2, 10):
            make_building(Vector3(x, 0, z), Vector3(7, rng.randf_range(8, 20), 7))

func create_village():
    var village_material := StandardMaterial3D.new()
    village_material.albedo_color = Color(0.65, 0.48, 0.30)

    for x in range(28, 65, 12):
        for z in range(-27, 10, 12):
            var height := rng.randf_range(4, 6)
            var house := MeshInstance3D.new()
            var mesh := BoxMesh.new()
            mesh.size = Vector3(7, height, 7)
            house.mesh = mesh
            house.position = Vector3(x, height / 2.0, z)
            house.material_override = village_material
            add_child(house)

func make_building(pos: Vector3, dimensions: Vector3):
    var building := MeshInstance3D.new()
    var mesh := BoxMesh.new()
    mesh.size = dimensions
    building.mesh = mesh
    building.position = pos + Vector3(0, dimensions.y / 2.0, 0)
    building.material_override = building_material
    add_child(building)

func is_tree_position_clear(x: float, z: float) -> bool:
    if abs(x) < 7 or abs(z) < 7:
        return false

    if x > -42 and x < 5 and z > -32 and z < 8:
        return false

    if x > 21 and x < 72 and z > -34 and z < 17:
        return false

    if Vector2(x, z).distance_to(Vector2(0, 30)) < 10:
        return false

    return true

func create_trees():
    var generated := 0
    var attempts := 0

    while generated < TREE_TARGET and attempts < 1000:
        attempts += 1

        var x := rng.randf_range(-85, 85)
        var z := rng.randf_range(-85, 85)

        if not is_tree_position_clear(x, z):
            continue

        var tree := TREE_SCENE.instantiate() as Node3D
        if tree == null:
            continue

        add_child(tree)
        tree.position = Vector3(x, terrain_height(x, z), z)
        tree.rotation.y = rng.randf_range(0.0, TAU)

        var scale_value := rng.randf_range(0.85, 1.25)
        tree.scale = Vector3.ONE * scale_value

        generated += 1

    print("Open World: ", generated, " real trees generated.")

func create_player():
    var player_script = load("res://scripts/player.gd")
    if player_script == null:
        push_error("Player script not found!")
        return

    var player := CharacterBody3D.new()
    player.name = "Player"
    player.set_script(player_script)
    player.position = Vector3(0, 1.1, 30)
    add_child(player)

func create_day_night():
    var day_night_script = load("res://scripts/day_night.gd")
    if day_night_script == null:
        push_error("Day night script not found!")
        return

    var day_night := Node.new()
    day_night.name = "DayNight"
    day_night.set_script(day_night_script)
    add_child(day_night)
