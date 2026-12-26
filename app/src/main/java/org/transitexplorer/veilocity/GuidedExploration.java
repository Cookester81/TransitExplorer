package org.transitexplorer.veilocity;

import java.util.Locale;
import java.util.regex.Pattern;

/** Geographic hints, not a journey planner. One pass over already-read stops. */
final class GuidedExploration {
    private static final Pattern HUB = Pattern.compile(
            "(station|terminal|bus loop|transit centre|transit center|yorkdale| go$)");
    static final int BLUE = 0xff9acbff;
    static final int BLUE_BACKGROUND = 0xff293a43;

    static boolean interchange(String name, String locationType) {
        return "1".equals(locationType) ||
                (name != null && HUB.matcher(name.toLowerCase(Locale.ROOT)).find());
    }

    static double remaining(double[] position, double[] destination) {
        if (!JourneyConnections.validPosition(position) ||
                !JourneyConnections.validPosition(destination)) return Double.POSITIVE_INFINITY;
        double lat1 = Math.toRadians(position[0]), lat2 = Math.toRadians(destination[0]);
        double dh = (lat2-lat1)/2, dl = Math.toRadians(destination[1]-position[1])/2;
        double h = Math.sin(dh)*Math.sin(dh)+Math.cos(lat1)*Math.cos(lat2)*Math.sin(dl)*Math.sin(dl);
        return 12742000*Math.asin(Math.sqrt(Math.max(0,Math.min(1,h))));
    }

    // Avoid a hint for trivial movements. Use a small minimum on short trips,
    // and cap the threshold on longer trips.
    static double minimumProgress(double initial) {
        return Math.max(250, Math.min(1000, initial*.05));
    }

    static boolean meaningful(double initial, double remaining) {
        return Double.isFinite(initial) && Double.isFinite(remaining)
                && initial > JourneyConnections.WALK_RADIUS_METRES
                && initial - remaining >= minimumProgress(initial);
    }

    static final class Suggestions {
        final double initial;
        int closest = -1, firstHub = -1, secondHub = -1;
        double nearest = Double.POSITIVE_INFINITY, firstDistance = Double.POSITIVE_INFINITY,
                secondDistance = Double.POSITIVE_INFINITY;
        String firstName, secondName;

        Suggestions(double initial) { this.initial = initial; }

        /** Only eligible later alighting stops may be passed to this method. */
        void consider(int index, double remaining, boolean hub, String name) {
            if (!meaningful(initial,remaining)) return;
            if (remaining < nearest) { closest=index; nearest=remaining; }
            if (!hub) return;
            // Keep two distinct interchange names without sorting the stop sequence.
            String key = name == null ? "" : name.trim().toLowerCase(Locale.ROOT);
            if (key.equals(firstName)) {
                if (remaining < firstDistance) { firstHub=index; firstDistance=remaining; }
                return;
            }
            if (key.equals(secondName)) {
                if (remaining >= secondDistance) return;
                secondHub=index; secondDistance=remaining;
                if (secondDistance < firstDistance) swapHubs();
                return;
            }
            if (remaining < firstDistance) {
                secondHub=firstHub; secondName=firstName; secondDistance=firstDistance;
                firstHub=index; firstName=key; firstDistance=remaining;
            } else if (remaining < secondDistance) {
                secondHub=index; secondName=key; secondDistance=remaining;
            }
        }

        private void swapHubs() {
            int index=firstHub; firstHub=secondHub; secondHub=index;
            double distance=firstDistance; firstDistance=secondDistance; secondDistance=distance;
            String name=firstName; firstName=secondName; secondName=name;
        }

        boolean suggested(int index) { return index>=0 && (index==closest || index==firstHub || index==secondHub); }
        boolean hub(int index) { return index>=0 && (index==firstHub || index==secondHub); }
    }
}
