package com.telepathicgrunt.the_bumblezone.utils;
// Source: https://github.com/KdotJPG/Noise-Extras/blob/master/CachedColumnNoise/OpenSimplex2CachedColumnNoise.java
/**
 * OpenSimplex2 noise, speed-optimized for column generation.
 * Lock in an X/Z position, and call getForY(y) for each successive Y position.
 * It remembers enough of the current state of the noise to achieve a ~2.6x speedup.
 *
 * Works best for small steps in Y. Larger steps may see diminished performance gains.
 * Therefore it is more ideal a step towards avoiding interpolation, than to use with it.
 * Works great with conditional noise layer skipping!
 *
 * Uses "Improve XZ Planes" domain rotation to reduce subtle diagonal patterns.
 * ... and also to simplify the implementation.
 *
 * Not recommended for 2D noise where X and Y are both horizontal, as there is some bias.
 * I may later release noise better suited to this purpose.
 *
 * @author K.jpg
 */

public class OpenSimplex2CachedColumnNoise {

    private static final double ROOT3 = 1.7320508075688772;
    private static final double ROOT3OVER3 = 0.577350269189626;

    private static final long PRIME_X = 0x5205402B9270C86FL;
    private static final long PRIME_Y = 0x598CD327003817B5L;
    private static final long PRIME_Z = 0x5BCC226E9FA0BACBL;
    private static final long HASH_MULTIPLIER = 0x53A3F72DEEC546F5L;
    private static final long SEED_FLIP_3D = -0x52D547B2E96ED629L;

    private static final int N_GRADIENTS_3D_BASE_EXPONENT = 4;
    private static final int N_GRADIENTS_3D_MULTIPLIER = 3;
    private static final int N_GRADIENTS_3D_MULTIPLIER_COVERAGE_EXPONENT = 2;
    private static final int GRADIENTS_3D_BITS_CONSIDERED = 31 - N_GRADIENTS_3D_MULTIPLIER_COVERAGE_EXPONENT;
    private static final int GRADIENTS_3D_HASH_MASK = (1 << GRADIENTS_3D_BITS_CONSIDERED) - 1;
    private static final int GRADIENT_VECTOR_3D_LENGTH_PADDED_EXPONENT = 2;
    private static final int GRADIENTS_3D_BIT_SHIFT = GRADIENTS_3D_BITS_CONSIDERED - N_GRADIENTS_3D_BASE_EXPONENT - GRADIENT_VECTOR_3D_LENGTH_PADDED_EXPONENT;
    private static final int GRADIENTS_3D_SELECTION_MASK = ((1 << (N_GRADIENTS_3D_BASE_EXPONENT + N_GRADIENTS_3D_MULTIPLIER_COVERAGE_EXPONENT)) - 1) << GRADIENT_VECTOR_3D_LENGTH_PADDED_EXPONENT;

    private final long seed;

    public OpenSimplex2CachedColumnNoise(long seed) {
        this.seed = seed;
    }

    public ColumnGenerator columnGenerator() {
        return new ColumnGenerator();
    }

    public class ColumnGenerator {

        private double xs, zs, xzr;
        private double localMinY, localMaxY;

        private double g0b, g1b, g2b, g3b;
        private double g0v, g1v, g2v, g3v;
        private double y0, y1, y2, y3;
        private double xzFalloff0, xzFalloff1, xzFalloff2, xzFalloff3;

        protected ColumnGenerator() {
            localMinY = Double.POSITIVE_INFINITY;
        }

        public void setXZ(double x, double z) {

            // Domain rotation, start
            double xz = x + z;
            double s2 = xz * -0.211324865405187;
            this.xs = x + s2;
            this.zs = z + s2;
            this.xzr = xz * -ROOT3OVER3;

            localMinY = Double.POSITIVE_INFINITY;
        }

        public double getForY(double y) {

            if (y < localMinY || y > localMaxY) {

                // Domain rotation, finish
                double yy = y * ROOT3OVER3;
                double xr = xs + yy;
                double zr = zs + yy;
                double yr = xzr + yy;

                // Grid base and bounds
                int xrb = fastRound(xr), yrb = fastRound(yr), zrb = fastRound(zr);
                long xrbp = xrb * PRIME_X, yrbp = yrb * PRIME_Y, zrbp = zrb * PRIME_Z;
                double xri = xr - xrb, yri = yr - yrb, zri = zr - zrb;

                // -1 if positive, 1 if negative
                int xNSign = (int)(-1.0 - xri) | 1;
                int yNSign = (int)(-1.0 - yri) | 1;
                int zNSign = (int)(-1.0 - zri) | 1;

                // Absolute values, using the above
                double axri = xNSign * -xri;
                double ayri = yNSign * -yri;
                double azri = zNSign * -zri;

                long seedHere = seed;
                for (int l = 0; ; l++)
                {
                    // Get delta x and z in world-space coordinates away from grid base.
                    // This way we can avoid re-computing the stuff for X and Z, and
                    // only update for Y as Y updates.
                    double s2i = (xri + zri) * -0.211324865405187 - (yri * ROOT3OVER3);
                    double xi0 = xri + s2i;
                    double zi0 = zri + s2i;
                    double yi0 = (xri + zri) * ROOT3OVER3 + (yri * ROOT3OVER3);

                    // Closest vertex on this half-grid
                    int gi = gradIndex(seedHere, xrbp, yrbp, zrbp);

                    // Its gradient and falloff data
                    g0b = RGRADIENTS_3D[gi | 0] * xi0 + RGRADIENTS_3D[gi | 1] * zi0; g0v = RGRADIENTS_3D[gi | 2];
                    xzFalloff0 = 0.6 - xi0 * xi0 - zi0 * zi0;
                    y0 = y - yi0;

                    // Find second-closest vertex
                    if (axri >= ayri && axri >= azri) {
                        gi = gradIndex(seedHere, xrbp - xNSign * PRIME_X, yrbp, zrbp);

                        // Position of this vertex, in world-space coordinates
                        double xi = xi0 + xNSign * 0.788675134594813, zi = zi0 + xNSign * -0.211324865405187, yi = yi0 + xNSign * ROOT3OVER3;

                        // Gradient and falloff data
                        g1b = RGRADIENTS_3D[gi | 0] * xi + RGRADIENTS_3D[gi | 1] * zi; g1v = RGRADIENTS_3D[gi | 2];
                        xzFalloff1 = 0.6 - xi * xi - zi * zi;
                        y1 = y - yi;

                        // One of the planar boundaries where the state of the noise changes lies between the two
                        // diagonally-opposite vertices on the other half-grid which connect to that half-grid's
                        // closest vertex via edges perpendicular to the edge formed on this half-grid.
                        // We store to localMinY, but we don't yet know if it's the min or the max.
                        // We'll resolve that later.
                        localMinY = y - (ROOT3 / 2) * (yri + zri);
                    } else if (ayri > axri && ayri >= azri) {
                        gi = gradIndex(seedHere, xrbp, yrbp - yNSign * PRIME_Y, zrbp);
                        double xi = xi0 + yNSign * -ROOT3OVER3, zi = zi0 + yNSign * -ROOT3OVER3, yi = yi0 + yNSign * ROOT3OVER3;
                        g1b = RGRADIENTS_3D[gi | 0] * xi + RGRADIENTS_3D[gi | 1] * zi; g1v = RGRADIENTS_3D[gi | 2];
                        xzFalloff1 = 0.6 - xi * xi - zi * zi;
                        y1 = y - yi;
                        localMinY = y - (ROOT3 / 2) * (xri + zri);
                    } else {
                        gi = gradIndex(seedHere, xrbp, yrbp, zrbp - zNSign * PRIME_Z);
                        double xi = xi0 + zNSign * -0.211324865405187, zi = zi0 + zNSign * 0.788675134594813, yi = yi0 + zNSign * ROOT3OVER3;
                        g1b = RGRADIENTS_3D[gi | 0] * xi + RGRADIENTS_3D[gi | 1] * zi; g1v = RGRADIENTS_3D[gi | 2];
                        xzFalloff1 = 0.6 - xi * xi - zi * zi;
                        y1 = y - yi;
                        localMinY = y - (ROOT3 / 2) * (xri + yri);
                    }

                    if (l == 1) break;

                    // Flip everyhing to reference the closest vertex on the other half-grid
                    axri = 0.5f - axri;
                    ayri = 0.5f - ayri;
                    azri = 0.5f - azri;
                    xri = xNSign * axri;
                    yri = yNSign * ayri;
                    zri = zNSign * azri;
                    xrbp += (xNSign >> 1) & PRIME_X;
                    yrbp += (yNSign >> 1) & PRIME_Y;
                    zrbp += (zNSign >> 1) & PRIME_Z;
                    seedHere ^= SEED_FLIP_3D;
                    xNSign = -xNSign;
                    yNSign = -yNSign;
                    zNSign = -zNSign;

                    // Shift these over to vacate them for the other iteration.
                    g2b = g0b;
                    g3b = g1b;
                    g2v = g0v;
                    g3v = g1v;
                    y2 = y0;
                    y3 = y1;
                    xzFalloff2 = xzFalloff0;
                    xzFalloff3 = xzFalloff1;
                    localMaxY = localMinY;
                }

                // It isn't guaranteed which will be the min or max, so correct that here.
                if (localMinY > localMaxY) {
                    double temp = localMaxY;
                    localMaxY = localMinY;
                    localMinY = temp;
                }
            }
            double value = 0;

            double dy0 = y - y0;
            double dy0Sq = dy0 * dy0;
            if (xzFalloff0 > dy0Sq) {
                double falloff = xzFalloff0 - dy0Sq;
                falloff *= falloff;
                value = falloff * falloff * (g0b + g0v * dy0);
            }

            double dy1 = y - y1;
            double dy1Sq = dy1 * dy1;
            if (xzFalloff1 > dy1Sq) {
                double falloff = xzFalloff1 - dy1Sq;
                falloff *= falloff;
                value += falloff * falloff * (g1b + g1v * dy1);
            }

            double dy2 = y - y2;
            double dy2Sq = dy2 * dy2;
            if (xzFalloff2 > dy2Sq) {
                double falloff = xzFalloff2 - dy2Sq;
                falloff *= falloff;
                value += falloff * falloff * (g2b + g2v * dy2);
            }

            double dy3 = y - y3;
            double dy3Sq = dy3 * dy3;
            if (xzFalloff3 > dy3Sq) {
                double falloff = xzFalloff3 - dy3Sq;
                falloff *= falloff;
                value += falloff * falloff * (g3b + g3v * dy3);
            }

            return value;
        }

    }

    private static int fastRound(double x) {
        return (int)(x >= 0 ? x + 0.5 : x - 0.5);
    }

    private int gradIndex(long seed, long xrvp, long yrvp, long zrvp) {
        long hash = (seed ^ xrvp) ^ (yrvp ^ zrvp);
        hash *= HASH_MULTIPLIER;
        hash ^= hash >> (64 - GRADIENTS_3D_BITS_CONSIDERED);

        int index = (int)hash & GRADIENTS_3D_HASH_MASK;
        index = (index * N_GRADIENTS_3D_MULTIPLIER) >> GRADIENTS_3D_BIT_SHIFT;
        index &= GRADIENTS_3D_SELECTION_MASK;

        return index;
    }

    private static final double[] RGRADIENTS_3D = {
            2.22474487139,       2.22474487139,      -1.0,                 0.0f,
            2.22474487139,       2.22474487139,       1.0,                 0.0f,
            3.0862664687972017,  1.1721513422464978,  0.0,                 0.0f,
            1.1721513422464978,  3.0862664687972017,  0.0,                 0.0f,
            -2.22474487139,       2.22474487139,      -1.0,                 0.0f,
            -2.22474487139,       2.22474487139,       1.0,                 0.0f,
            -1.1721513422464978,  3.0862664687972017,  0.0,                 0.0f,
            -3.0862664687972017,  1.1721513422464978,  0.0,                 0.0f,
            -1.0,                -2.22474487139,      -2.22474487139,       0.0f,
            1.0,                -2.22474487139,      -2.22474487139,       0.0f,
            0.0,                -3.0862664687972017, -1.1721513422464978,  0.0f,
            0.0,                -1.1721513422464978, -3.0862664687972017,  0.0f,
            -1.0,                -2.22474487139,       2.22474487139,       0.0f,
            1.0,                -2.22474487139,       2.22474487139,       0.0f,
            0.0,                -1.1721513422464978,  3.0862664687972017,  0.0f,
            0.0,                -3.0862664687972017,  1.1721513422464978,  0.0f,
            -2.22474487139,      -2.22474487139,      -1.0,                 0.0f,
            -2.22474487139,      -2.22474487139,       1.0,                 0.0f,
            -3.0862664687972017, -1.1721513422464978,  0.0,                 0.0f,
            -1.1721513422464978, -3.0862664687972017,  0.0,                 0.0f,
            -2.22474487139,      -1.0,                -2.22474487139,       0.0f,
            -2.22474487139,       1.0,                -2.22474487139,       0.0f,
            -1.1721513422464978,  0.0,                -3.0862664687972017,  0.0f,
            -3.0862664687972017,  0.0,                -1.1721513422464978,  0.0f,
            -2.22474487139,      -1.0,                 2.22474487139,       0.0f,
            -2.22474487139,       1.0,                 2.22474487139,       0.0f,
            -3.0862664687972017,  0.0,                 1.1721513422464978,  0.0f,
            -1.1721513422464978,  0.0,                 3.0862664687972017,  0.0f,
            -1.0,                 2.22474487139,      -2.22474487139,       0.0f,
            1.0,                 2.22474487139,      -2.22474487139,       0.0f,
            0.0,                 1.1721513422464978, -3.0862664687972017,  0.0f,
            0.0,                 3.0862664687972017, -1.1721513422464978,  0.0f,
            -1.0,                 2.22474487139,       2.22474487139,       0.0f,
            1.0,                 2.22474487139,       2.22474487139,       0.0f,
            0.0,                 3.0862664687972017,  1.1721513422464978,  0.0f,
            0.0,                 1.1721513422464978,  3.0862664687972017,  0.0f,
            2.22474487139,      -2.22474487139,      -1.0,                 0.0f,
            2.22474487139,      -2.22474487139,       1.0,                 0.0f,
            1.1721513422464978, -3.0862664687972017,  0.0,                 0.0f,
            3.0862664687972017, -1.1721513422464978,  0.0,                 0.0f,
            2.22474487139,      -1.0,                -2.22474487139,       0.0f,
            2.22474487139,       1.0,                -2.22474487139,       0.0f,
            3.0862664687972017,  0.0,                -1.1721513422464978,  0.0f,
            1.1721513422464978,  0.0,                -3.0862664687972017,  0.0f,
            2.22474487139,      -1.0,                 2.22474487139,       0.0f,
            2.22474487139,       1.0,                 2.22474487139,       0.0f,
            1.1721513422464978,  0.0,                 3.0862664687972017,  0.0f,
            3.0862664687972017,  0.0,                 1.1721513422464978,  0.0f
    };

    private static final double NORMALIZING_DIVISOR_3D = 0.07969837668935331;
    static {
        for (int i = 0; i < RGRADIENTS_3D.length; i += 4) {
            double gx = RGRADIENTS_3D[i | 0];
            double gy = RGRADIENTS_3D[i | 1];
            double gz = RGRADIENTS_3D[i | 2];

            // Rotate and apply noise normalizing constant
            // Store as XZY so X and Z are next to each other when we read them at the same time.
            double s2 = (gx + gz) * -0.211324865405187 + gy * 0.577350269189626;
            RGRADIENTS_3D[i | 0] = (gx + s2) / NORMALIZING_DIVISOR_3D;
            RGRADIENTS_3D[i | 1] = (gz + s2) / NORMALIZING_DIVISOR_3D;
            RGRADIENTS_3D[i | 2] = (gy - gx - gz) * (ROOT3OVER3 / NORMALIZING_DIVISOR_3D);
        }
    }

}