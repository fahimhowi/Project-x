extends Node

var world_environment: WorldEnvironment
var sky_material: ProceduralSkyMaterial
var sun: DirectionalLight3D

var time_of_day := 8.0
var cycle_duration := 600.0

func _ready():
    for child in get_parent().get_children():
        if child is WorldEnvironment:
            world_environment = child
        elif child is DirectionalLight3D:
            sun = child

    if world_environment == null or sun == null:
        push_error("Day Night: Environment or Sun not found")
        return

    sky_material = world_environment.environment.sky.sky_material as ProceduralSkyMaterial
    update_lighting()

func _process(delta):
    time_of_day = fposmod(
        time_of_day + (24.0 / cycle_duration) * delta,
        24.0
    )
    update_lighting()

func update_lighting():
    var daylight = clamp(
        sin((time_of_day - 6.0) * PI / 12.0),
        0.0,
        1.0
    )

    var night_top = Color(0.008, 0.015, 0.055)
    var day_top = Color(0.12, 0.3, 0.58)

    var night_horizon = Color(0.025, 0.035, 0.075)
    var day_horizon = Color(0.65, 0.78, 0.9)

    sky_material.sky_top_color = night_top.lerp(day_top, daylight)
    sky_material.sky_horizon_color = night_horizon.lerp(day_horizon, daylight)

    sky_material.ground_bottom_color = Color(0.015, 0.02, 0.025).lerp(
        Color(0.18, 0.2, 0.16), daylight
    )

    sky_material.ground_horizon_color = Color(0.04, 0.05, 0.07).lerp(
        Color(0.55, 0.62, 0.55), daylight
    )

    var environment = world_environment.environment
    environment.ambient_light_energy = lerp(0.12, 0.65, daylight)

    sun.rotation_degrees.x = (time_of_day / 24.0) * 360.0 - 90.0
    sun.light_energy = lerp(0.08, 1.2, daylight)
    sun.light_color = Color(0.45, 0.55, 0.85).lerp(
        Color(1.0, 0.91, 0.78), daylight
    )
