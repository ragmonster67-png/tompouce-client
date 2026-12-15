package com.spcheats.render;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/**
 * Projects world coordinates onto the (GUI scaled) screen using the player's
 * view direction. Calibrated for the first-person camera with the FOV from
 * the options (it ignores the small dynamic FOV changes from sprinting, etc.).
 */
final class Projector {
	private final double ex, ey, ez;       // eye position
	private final double fx, fy, fz;       // forward
	private final double rx, rz;           // right (ry is always 0)
	private final double ux, uy, uz;       // up
	private final double tanHalfFov;
	private final double aspect;
	final int width;
	final int height;

	Projector(LocalPlayer p, float partialTick, double fovDegrees, int width, int height) {
		Vec3 eye = p.getEyePosition(partialTick);
		this.ex = eye.x;
		this.ey = eye.y;
		this.ez = eye.z;

		double yaw = Math.toRadians(Mth.lerp(partialTick, p.yRotO, p.getYRot()));
		double pitch = Math.toRadians(Mth.lerp(partialTick, p.xRotO, p.getXRot()));
		double cosPitch = Math.cos(pitch);

		this.fx = -Math.sin(yaw) * cosPitch;
		this.fy = -Math.sin(pitch);
		this.fz = Math.cos(yaw) * cosPitch;

		this.rx = -Math.cos(yaw);
		this.rz = -Math.sin(yaw);

		// up = right x forward (with right.y == 0)
		this.ux = -rz * fy;
		this.uy = rz * fx - rx * fz;
		this.uz = rx * fy;

		this.tanHalfFov = Math.tan(Math.toRadians(fovDegrees) / 2.0);
		this.width = width;
		this.height = height;
		this.aspect = (double) width / (double) height;
	}

	/**
	 * @param out receives x, y (screen) and depth
	 * @return false if the point is behind the camera
	 */
	boolean project(double x, double y, double z, double[] out) {
		double dx = x - ex;
		double dy = y - ey;
		double dz = z - ez;

		double depth = dx * fx + dy * fy + dz * fz;
		if (depth < 0.05) return false;

		double nx = (dx * rx + dz * rz) / (depth * tanHalfFov * aspect);
		double ny = (dx * ux + dy * uy + dz * uz) / (depth * tanHalfFov);

		out[0] = (0.5 + 0.5 * nx) * width;
		out[1] = (0.5 - 0.5 * ny) * height;
		out[2] = depth;
		return true;
	}

	/** Point on the screen edge pointing towards a target (also works behind you). */
	void edgePoint(double x, double y, double z, double[] out) {
		double dx = x - ex;
		double dy = y - ey;
		double dz = z - ez;

		double sx = dx * rx + dz * rz;
		double sy = dx * ux + dy * uy + dz * uz;
		double len = Math.hypot(sx, sy);
		if (len < 1.0e-6) {
			sx = 0;
			sy = -1; // straight behind or ahead: point down
			len = 1;
		}

		double dirX = sx / len;
		double dirY = -sy / len; // screen Y grows downwards

		double halfW = width / 2.0 - 12;
		double halfH = height / 2.0 - 12;
		double tx = Math.abs(dirX) < 1.0e-9 ? Double.MAX_VALUE : Math.abs(halfW / dirX);
		double ty = Math.abs(dirY) < 1.0e-9 ? Double.MAX_VALUE : Math.abs(halfH / dirY);
		double t = Math.min(tx, ty);

		out[0] = width / 2.0 + dirX * t;
		out[1] = height / 2.0 + dirY * t;
		out[2] = -1;
	}
}
