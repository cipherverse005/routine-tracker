# Smart Bike — Ride Vision (ECS project)

Phone-based smart bike assistant.

- **index.html — Ride Vision (build v4, landscape only):** phone camera = bike front view
  (auto-turned upright when the phone is held sideways), AI object detection (COCO-SSD)
  with a 10 m warning, boxes labelled HUMAN or OBJECT (class), round ACCEL / BRAKE buttons,
  lean sensing.
- **tilt.html — Tilt alarm (build v2):** handlebar lean simulator driven by the phone's
  tilt sensor (SAFE / CAUTION / DANGER, LEDs, buzzer).

Open over HTTPS: https://cipherverse005.github.io/routine-tracker/
(camera and motion sensors need HTTPS — a page opened from Files/Downloads is blocked by Chrome).
