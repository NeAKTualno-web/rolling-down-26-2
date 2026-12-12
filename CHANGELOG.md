# Changelog

## 0.2.1
- Fix: the swimming pose in the air did not apply, because vanilla players report `isSwimming()` as false
  whenever their abilities say they are flying. The pose is now forced on `Player.isSwimming()` itself.

## 0.2.0
- Flying in creative now puts you into the swimming pose: the body lies flat and follows the camera
  (pitch and roll), the hitbox is 0.6 blocks high, so you can fly through one-block gaps.
- The mod now also works on servers (environment `*`): the server gives creative flyers in the air the
  swimming pose, so one-block gaps are accepted there as well. Install it on both sides.

## 0.1.0
- First version: free creative flight with camera-relative movement.
