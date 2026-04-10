package deco;

public class homeService implements HealthServiceDeco
{

	HealthServiceDeco h;
	int km;

	public homeService(HealthServiceDeco i, int km)
	{
		super();
		this.h = i;
		this.km = km;
	}

	@Override
	public String getDescription()
	{ return h.getDescription() + "\n[Home Service Fee] " + getCost(); }

	@Override
	public double getCost()
	{ 
		return h.getCost() + (100 + 2*km);
	}

}
