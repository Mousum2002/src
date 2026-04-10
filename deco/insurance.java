package deco;

public class insurance implements HealthServiceDeco
{
	HealthServiceDeco h;
	double multiplier;

	public insurance(HealthServiceDeco h, double multiplier)
	{
		super();
		this.h = h;
		this.multiplier = multiplier;
	}

	@Override
	public String getDescription()
	{ // TODO Auto-generated method stub
		return h.getDescription() + "\n[After Insurence discount " + multiplier * 100 + "%] " + getCost();
	}

	@Override
	public double getCost()
	{ // TODO Auto-generated method stub
		return h.getCost() * multiplier;
	}

}
