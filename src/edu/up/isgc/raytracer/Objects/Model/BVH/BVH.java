package edu.up.isgc.raytracer.Objects.Model.BVH;

import edu.up.isgc.raytracer.Objects.Vector3;
import edu.up.isgc.raytracer.Objects.Camera.Camera;
import edu.up.isgc.raytracer.Objects.Model.Object3D;
import edu.up.isgc.raytracer.Physics.Ray;
import edu.up.isgc.raytracer.Physics.Intersections.BoundingBox;
import edu.up.isgc.raytracer.Physics.Intersections.Intersection;

import java.util.List;
import java.util.ArrayList;
import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.RecursiveTask;

/**
 * Optimized BVH (Bounding Volume Hierarchy) with improved performance for large datasets.
 * Uses Surface Area Heuristic (SAH) for better split quality and controlled parallelism.
 */
public class BVH extends Object3D {
    private Object3D left, right;
    private List<Object3D> listTriangles;

    private static final int MAX_OBJECTS_PER_LEAF = 4; 
    private static final int MAX_DEPTH = 32;
    private static final int PARALLEL_THRESHOLD = 1000; // Only use threading for large datasets
    private static final ForkJoinPool THREAD_POOL = new ForkJoinPool(
        Math.min(Runtime.getRuntime().availableProcessors(), 4) // Limit thread count
    );

    public BVH(List<Object3D> objects) {
        super(null, null, null, null);
        if (objects == null || objects.isEmpty()) {
            this.left = this.right = null;
            this.listTriangles = new ArrayList<>();
            return;
        }
        
        setListTriangles(new ArrayList<>(objects)); // Defensive copy
        setBoundingBox();
        
        try {
            if (objects.size() > PARALLEL_THRESHOLD) {
                // Use parallel construction for large datasets
                BVHBuilder task = new BVHBuilder(new ArrayList<>(objects), 0, this);
                THREAD_POOL.invoke(task);
            } else {
                // Sequential construction for smaller datasets
                createBVHSequential(new ArrayList<>(objects), 0);
            }
        } catch (Exception e) {
            // Fall back to sequential construction if parallel fails
            System.err.println("Parallel BVH construction failed, falling back to sequential: " + e.getMessage());
            createBVHSequential(new ArrayList<>(objects), 0);
        }
    }

    /**
     * Sequential BVH construction - faster for smaller datasets due to no threading overhead.
     */
    private void createBVHSequential(List<Object3D> objects, int depth) {
        int n = objects.size();
        
        if (n <= MAX_OBJECTS_PER_LEAF || depth >= MAX_DEPTH) {
            createLeafNode(objects);
            return;
        }

        // Find best split using Surface Area Heuristic
        Split bestSplit = findBestSplit(objects);
        if (bestSplit == null) {
            createLeafNode(objects);
            return;
        }

        // Partition objects based on best split
        List<Object3D> leftObjects = new ArrayList<>();
        List<Object3D> rightObjects = new ArrayList<>();
        
        for (Object3D obj : objects) {
            if (obj != null && obj.getBoundingBox() != null && obj.getBoundingBox().getCenter() != null) {
                double centroid = obj.getBoundingBox().getCenter().get(bestSplit.axis);
                if (centroid < bestSplit.position) {
                    leftObjects.add(obj);
                } else {
                    rightObjects.add(obj);
                }
            }
        }

        // Ensure both sides have objects (fallback to median split)
        if (leftObjects.isEmpty() || rightObjects.isEmpty()) {
            int mid = n / 2;
            leftObjects = new ArrayList<>(objects.subList(0, mid));
            rightObjects = new ArrayList<>(objects.subList(mid, n));
        }

        // Recursively build children
        if (!leftObjects.isEmpty()) {
            BVH leftChild = new BVH();
            leftChild.setListTriangles(new ArrayList<>(leftObjects));
            leftChild.setBoundingBox();
            leftChild.createBVHSequential(leftObjects, depth + 1);
            setLeft(leftChild);
        }
        
        if (!rightObjects.isEmpty()) {
            BVH rightChild = new BVH();
            rightChild.setListTriangles(new ArrayList<>(rightObjects));
            rightChild.setBoundingBox();
            rightChild.createBVHSequential(rightObjects, depth + 1);
            setRight(rightChild);
        }

        // Update our list to contain all objects and recalculate bounding box
        setListTriangles(new ArrayList<>(objects));
        setBoundingBox();
    }

    /**
     * Private constructor for internal nodes
     */
    private BVH() {
        super(null, null, null, null);
        this.listTriangles = new ArrayList<>();
    }

    /**
     * Creates a leaf node from the given objects
     */
    private void createLeafNode(List<Object3D> objects) {
        int n = objects.size();
        if (n == 1) {
            setLeft(objects.get(0));
            setRight(null);
        } else if (n == 2) {
            setLeft(objects.get(0));
            setRight(objects.get(1));
        } else {
            // For more than 2 objects, split them between left and right
            int mid = n / 2;
            setLeft(new BVHLeaf(new ArrayList<>(objects.subList(0, mid))));
            setRight(new BVHLeaf(new ArrayList<>(objects.subList(mid, n))));
        }
        setListTriangles(new ArrayList<>(objects)); // Keep reference to all objects
        setBoundingBox();
    }

    /**
     * Parallel BVH builder using ForkJoinPool for better thread management
     */
    private static class BVHBuilder extends RecursiveTask<Void> {
        private final List<Object3D> objects;
        private final int depth;
        private final BVH node;

        BVHBuilder(List<Object3D> objects, int depth, BVH node) {
            this.objects = objects;
            this.depth = depth;
            this.node = node;
        }

        @Override
        protected Void compute() {
            int n = objects.size();
            
            if (n <= MAX_OBJECTS_PER_LEAF || depth >= MAX_DEPTH || n < PARALLEL_THRESHOLD / 4) {
                node.createBVHSequential(objects, depth);
                return null;
            }

            Split bestSplit = node.findBestSplit(objects);
            if (bestSplit == null) {
                node.createLeafNode(objects);
                return null;
            }

            // Partition objects
            List<Object3D> leftObjects = new ArrayList<>();
            List<Object3D> rightObjects = new ArrayList<>();
            
            for (Object3D obj : objects) {
                double centroid = obj.getBoundingBox().getCenter().get(bestSplit.axis);
                if (centroid < bestSplit.position) {
                    leftObjects.add(obj);
                } else {
                    rightObjects.add(obj);
                }
            }

            // Fallback to median split if needed
            if (leftObjects.isEmpty() || rightObjects.isEmpty()) {
                int mid = n / 2;
                leftObjects = new ArrayList<>(objects.subList(0, mid));
                rightObjects = new ArrayList<>(objects.subList(mid, n));
            }

            // Create child tasks
            BVHBuilder leftTask = null, rightTask = null;
            
            if (!leftObjects.isEmpty()) {
                BVH leftChild = new BVH();
                leftChild.setListTriangles(new ArrayList<>(leftObjects)); // Defensive copy
                leftChild.setBoundingBox(); // Set bounding box before assignment
                node.setLeft(leftChild);
                leftTask = new BVHBuilder(leftObjects, depth + 1, leftChild);
            }
            
            if (!rightObjects.isEmpty()) {
                BVH rightChild = new BVH();
                rightChild.setListTriangles(new ArrayList<>(rightObjects)); // Defensive copy
                rightChild.setBoundingBox(); // Set bounding box before assignment
                node.setRight(rightChild);
                rightTask = new BVHBuilder(rightObjects, depth + 1, rightChild);
            }

            // Execute tasks in parallel
            if (leftTask != null && rightTask != null) {
                leftTask.fork();
                rightTask.compute();
                leftTask.join();
            } else if (leftTask != null) {
                leftTask.compute();
            } else if (rightTask != null) {
                rightTask.compute();
            }

            node.setBoundingBox();
            return null;
        }
    }

    /**
     * Represents a potential split plane
     */
    private static class Split {
        final int axis;
        final double position;
        final double cost;

        Split(int axis, double position, double cost) {
            this.axis = axis;
            this.position = position;
            this.cost = cost;
        }
    }

    /**
     * Finds the best split using Surface Area Heuristic (SAH)
     * This results in much better tree quality than simple median splitting
     */
    private Split findBestSplit(List<Object3D> objects) {
        if (objects == null || objects.size() < 2) return null;

        BoundingBox nodeBounds = calculateBoundingBoxFast(objects);
        if (nodeBounds == null) return null;
        
        double nodeArea = nodeBounds.getSurfaceArea();
        if (nodeArea <= 0) return null; // Avoid division by zero
        
        Split bestSplit = null;
        double bestCost = Double.POSITIVE_INFINITY;

        // Test splits along each axis
        for (int axis = 0; axis < 3; axis++) {
            final int currentAxis = axis; // Make axis effectively final for lambda
            
            try {
                // Sort objects along this axis (only sort centroids for speed)
                objects.sort((a, b) -> {
                    if (a == null || b == null) return 0;
                    BoundingBox aBB = a.getBoundingBox();
                    BoundingBox bBB = b.getBoundingBox();
                    if (aBB == null || bBB == null) return 0;
                    Vector3 aCenter = aBB.getCenter();
                    Vector3 bCenter = bBB.getCenter();
                    if (aCenter == null || bCenter == null) return 0;
                    
                    double aVal = aCenter.get(currentAxis);
                    double bVal = bCenter.get(currentAxis);
                    return Double.compare(aVal, bVal);
                });

                // Test several split positions (not every possible position for speed)
                int numTests = Math.min(objects.size() - 1, 16);
                for (int i = 1; i <= numTests; i++) {
                    int splitIndex = (i * objects.size()) / (numTests + 1);
                    if (splitIndex <= 0 || splitIndex >= objects.size()) continue;
                    
                    List<Object3D> leftObjects = objects.subList(0, splitIndex);
                    List<Object3D> rightObjects = objects.subList(splitIndex, objects.size());
                    
                    if (leftObjects.isEmpty() || rightObjects.isEmpty()) continue;

                    // Calculate SAH cost
                    BoundingBox leftBounds = calculateBoundingBoxFast(leftObjects);
                    BoundingBox rightBounds = calculateBoundingBoxFast(rightObjects);
                    
                    if (leftBounds == null || rightBounds == null) continue;
                    
                    double leftArea = leftBounds.getSurfaceArea();
                    double rightArea = rightBounds.getSurfaceArea();
                    
                    if (leftArea < 0 || rightArea < 0) continue;
                    
                    // SAH cost formula: C = (leftArea/nodeArea * leftCount) + (rightArea/nodeArea * rightCount)
                    double cost = (leftArea / nodeArea) * leftObjects.size() + 
                                  (rightArea / nodeArea) * rightObjects.size();

                    if (cost < bestCost) {
                        bestCost = cost;
                        Object3D splitObj = objects.get(Math.max(0, splitIndex - 1));
                        if (splitObj != null && splitObj.getBoundingBox() != null && 
                            splitObj.getBoundingBox().getCenter() != null) {
                            double splitPos = splitObj.getBoundingBox().getCenter().get(currentAxis);
                            bestSplit = new Split(currentAxis, splitPos, cost);
                        }
                    }
                }
            } catch (Exception e) {
                // Skip this axis if there's an error
                continue;
            }
        }

        return bestSplit;
    }

    /**
     * Fast bounding box calculation without atomic operations or parallel streams
     */
    private static BoundingBox calculateBoundingBoxFast(List<Object3D> objects) {
        if (objects == null || objects.isEmpty()) return null;

        Vector3 min = new Vector3(Double.POSITIVE_INFINITY, Double.POSITIVE_INFINITY, Double.POSITIVE_INFINITY);
        Vector3 max = new Vector3(Double.NEGATIVE_INFINITY, Double.NEGATIVE_INFINITY, Double.NEGATIVE_INFINITY);

        for (Object3D obj : objects) {
            if (obj != null) {
                BoundingBox bb = obj.getBoundingBox();
                if (bb != null) {
                    Vector3 bbMin = bb.getMin();
                    Vector3 bbMax = bb.getMax();
                    
                    if (bbMin != null && bbMax != null) {
                        min = Vector3.minVector(min, bbMin);
                        max = Vector3.maxVector(max, bbMax);
                    }
                }
            }
        }

        return new BoundingBox(min, max);
    }

    /**
     * Updated calculateBoundingBox method for backward compatibility
     */
    public static BoundingBox calculateBoundingBox(List<Object3D> objects) {
        return calculateBoundingBoxFast(objects);
    }

    @Override
    public void setBoundingBox() {
        if (listTriangles != null && !listTriangles.isEmpty()) {
            setBoundingBox(calculateBoundingBoxFast(getListTriangles()));
        }
    }

    // Rest of the methods remain the same...
    @Override
    public Intersection getIntersection(Ray ray, double epsilon) {
        // Quick check against the node's bounding box
        if (getBoundingBox() == null || !BoundingBox.checkBoundingBox(ray, getBoundingBox())) {
            return null;
        }
        
        Object3D leftChild = getLeft();
        Object3D rightChild = getRight();
        
        // If this is a leaf node (no children but has objects), test objects directly
        if (leftChild == null && rightChild == null && listTriangles != null && !listTriangles.isEmpty()) {
            Intersection closest = null;
            double closestDistance = Double.POSITIVE_INFINITY;
            
            for (Object3D obj : listTriangles) {
                if (obj != null) {
                    Intersection intersection = obj.getIntersection(ray, epsilon);
                    if (intersection != null && intersection.getDistance() < closestDistance) {
                        closest = intersection;
                        closestDistance = intersection.getDistance();
                    }
                }
            }
            return closest;
        }
        
        // Otherwise, recurse to children
        Intersection leftIntersection = leftChild != null ? leftChild.getIntersection(ray, epsilon) : null;
        Intersection rightIntersection = rightChild != null ? rightChild.getIntersection(ray, epsilon) : null;

        // Return the closest intersection
        if (leftIntersection != null && rightIntersection != null) {
            return leftIntersection.getDistance() < rightIntersection.getDistance() ? 
                   leftIntersection : rightIntersection;
        } else if (leftIntersection != null) {
            return leftIntersection;
        } else {
            return rightIntersection;
        }
    }

    public Intersection getIntersection(Ray ray, double epsilon, double nearDistance, double farDistance, boolean allowInnerFaces) {
        // Quick check against the node's bounding box
        if (getBoundingBox() == null || !BoundingBox.checkBoundingBox(ray, getBoundingBox())) {
            return null;
        }
        
        Object3D leftChild = getLeft();
        Object3D rightChild = getRight();
        
        // If this is a leaf node (no children but has objects), test objects directly
        if (leftChild == null && rightChild == null && listTriangles != null && !listTriangles.isEmpty()) {
            Intersection closest = null;
            double closestDistance = Double.POSITIVE_INFINITY;
            
            for (Object3D obj : listTriangles) {
                if (obj != null) {
                    Intersection intersection = obj.getIntersection(ray, epsilon);
                    if (intersection != null && 
                        isValidIntersection(intersection, nearDistance, farDistance, allowInnerFaces) &&
                        intersection.getDistance() < closestDistance) {
                        closest = intersection;
                        closestDistance = intersection.getDistance();
                    }
                }
            }
            return closest;
        }
        
        // Otherwise, recurse to children
        Intersection leftIntersection = null;
        Intersection rightIntersection = null;
        
        if (leftChild != null) {
            if (leftChild instanceof BVH) {
                leftIntersection = ((BVH) leftChild).getIntersection(ray, epsilon, nearDistance, farDistance, allowInnerFaces);
            } else {
                leftIntersection = leftChild.getIntersection(ray, epsilon);
                if (leftIntersection != null && !isValidIntersection(leftIntersection, nearDistance, farDistance, allowInnerFaces)) {
                    leftIntersection = null;
                }
            }
        }
        
        if (rightChild != null) {
            if (rightChild instanceof BVH) {
                rightIntersection = ((BVH) rightChild).getIntersection(ray, epsilon, nearDistance, farDistance, allowInnerFaces);
            } else {
                rightIntersection = rightChild.getIntersection(ray, epsilon);
                if (rightIntersection != null && !isValidIntersection(rightIntersection, nearDistance, farDistance, allowInnerFaces)) {
                    rightIntersection = null;
                }
            }
        }

        // Return the closest valid intersection
        if (leftIntersection != null && rightIntersection != null) {
            return leftIntersection.getDistance() < rightIntersection.getDistance() ? 
                   leftIntersection : rightIntersection;
        } else if (leftIntersection != null) {
            return leftIntersection;
        } else {
            return rightIntersection;
        }
    }

    private boolean isValidIntersection(Intersection intersection, double nearDistance, double farDistance, boolean allowInnerFaces) {
        if (intersection == null) return false;
        
        double distance = intersection.getDistance();
        if (distance < nearDistance || distance > farDistance) {
            return false;
        }
        
        if (!allowInnerFaces && intersection.isInnerFace()) {
            return false;
        }
        
        return true;
    }

    @Override
    public double getDistance(Camera camera){
        Vector3 cameraOrigin = camera.getOrigin();
        Vector3 vectorDistance = Vector3.substractVector(getCentre(), cameraOrigin);
        return vectorDistance.magnitude();
    }

    @Override
    public List<Object3D> getNode(){
        return getListTriangles();
    }

    // Getters and setters
    public Object3D getLeft() { return left; }
    public void setLeft(Object3D left) { this.left = left; }
    public Object3D getRight() { return right; }
    public void setRight(Object3D right) { this.right = right; }
    public List<Object3D> getListTriangles() { return listTriangles; }
    public void setListTriangles(List<Object3D> listTriangles) { this.listTriangles = listTriangles; }
    public int getMAX_OBJECTS_PER_LEAF() { return MAX_OBJECTS_PER_LEAF; }
    public int getMAX_DEPTH() { return MAX_DEPTH; }
}